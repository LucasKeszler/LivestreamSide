package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.VideoAccess;
import com.example.livestreambackend.exception.AlreadyPurchasedException;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.*;
import com.example.livestreambackend.payment.PaymentProvider;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.EventRepository;
import com.example.livestreambackend.repository.PurchaseRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PurchaseServiceImpl implements PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final AccountRepository accountRepository;
    private final VideoRepository videoRepository;
    private final EventRepository eventRepository;
    private final PaymentProvider paymentProvider;
    private final ApplicationEventPublisher eventPublisher;

    public PurchaseServiceImpl(PurchaseRepository purchaseRepository,
                               AccountRepository accountRepository,
                               VideoRepository videoRepository,
                               EventRepository eventRepository,
                               PaymentProvider paymentProvider,
                               ApplicationEventPublisher eventPublisher) {
        this.purchaseRepository = purchaseRepository;
        this.accountRepository = accountRepository;
        this.videoRepository = videoRepository;
        this.eventRepository = eventRepository;
        this.paymentProvider = paymentProvider;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public Purchase buyVideo(String email, Long videoId) {
        Account account = findAccount(email);
        Video video = findVideo(videoId);

        // Buying a video you can already watch would just be paying twice.
        if (hasAccess(account, video)) {
            throw new AlreadyPurchasedException("You already have access to this video");
        }

        // Hidden videos (user story #18) are no longer for sale, also not via a direct link.
        if (video.isHidden()) {
            throw new NotFoundException("Videoen findes ikke");
        }

        // Unfinished purchase (customer clicked "Buy" earlier but did not pay): continue it.
        Optional<Purchase> unfinishedPurchase =
                purchaseRepository.findByAccountAndVideoAndStatus(account, video, PurchaseStatus.PENDING);
        if (unfinishedPurchase.isPresent()) {
            return unfinishedPurchase.get();
        }

        // New purchase: save it as PENDING, start the payment and store the provider's reference.
        Purchase purchase = purchaseRepository.save(Purchase.ofVideo(account, video));
        String paymentReference = paymentProvider.startPayment(purchase);
        purchase.attachPaymentReference(paymentReference);
        return purchase;
    }

    @Override
    @Transactional
    public Purchase buyYearPass(String email, Long eventId) {
        Account account = findAccount(email);
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found: " + eventId));

        // Admins already watch everything for free, so a year pass would be paid for nothing.
        if (account.getRole() == Role.ADMIN) {
            throw new AlreadyPurchasedException("Administrators already have access to all videos");
        }

        // Paying for a year pass you already have would just be paying twice.
        if (purchaseRepository.existsByAccountAndEventAndStatus(account, event, PurchaseStatus.PAID)) {
            throw new AlreadyPurchasedException("You already have a year pass for this event");
        }

        // Unfinished year pass (customer clicked "Buy" earlier but did not pay): continue it.
        Optional<Purchase> unfinished =
                purchaseRepository.findByAccountAndEventAndStatus(account, event, PurchaseStatus.PENDING);
        if (unfinished.isPresent()) {
            return unfinished.get();
        }

        // New year pass: save it as PENDING, start the payment and store the provider's reference.
        Purchase purchase = purchaseRepository.save(Purchase.ofYearPass(account, event));
        String paymentReference = paymentProvider.startPayment(purchase);
        purchase.attachPaymentReference(paymentReference);
        return purchase;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasAccessToVideo(String email, Long videoId) {
        return hasAccess(findAccount(email), findVideo(videoId));
    }

    @Override
    @Transactional(readOnly = true)
    public VideoAccess getVideoAccess(String email) {
        if (email == null) {
            return VideoAccess.none();
        }
        Account account = findAccount(email);
        if (account.getRole() == Role.ADMIN) {
            return VideoAccess.admin();
        }

        List<Purchase> paid = purchaseRepository.findByAccountAndStatusInOrderByPurchasedAtDesc(
                account, List.of(PurchaseStatus.PAID));
        Set<Long> videoIds = paid.stream()
                .filter(purchase -> purchase.getType() == PurchaseType.SINGLE_VIDEO)
                .map(purchase -> purchase.getVideo().getId())
                .collect(Collectors.toSet());
        Set<Long> eventIds = paid.stream()
                .filter(purchase -> purchase.getType() == PurchaseType.YEAR_PASS)
                .map(purchase -> purchase.getEvent().getId())
                .collect(Collectors.toSet());
        // A speaker watches their own talks for free ("Mine foredrag")
        Set<Long> ownVideoIds = account.getSpeaker() == null ? Set.of()
                : videoRepository.findDistinctBySpeakersId(account.getSpeaker().getId()).stream()
                .map(Video::getId)
                .collect(Collectors.toSet());
        return new VideoAccess(false, videoIds, eventIds, ownVideoIds);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Purchase> getPurchases(String email) {
        return purchaseRepository.findByAccountAndStatusInOrderByPurchasedAtDesc(findAccount(email), List.of(PurchaseStatus.PAID, PurchaseStatus.REFUNDED));
    }

    @Override
    @Transactional
    public Purchase confirmPurchase(String paymentReference) {
        Purchase purchase = purchaseRepository.findByPaymentReference(paymentReference)
                .orElseThrow(() -> new NotFoundException("No purchase with payment reference: " + paymentReference));
        purchase.markAsPaid();
        // The receipt mail (and anything else that reacts to a payment) listens for this event
        eventPublisher.publishEvent(new PurchasePaidEvent(purchase.getId()));
        return purchase;
    }

    @Override
    @Transactional
    public Purchase cancelPurchase(String paymentReference) {
        Purchase purchase = purchaseRepository.findByPaymentReference(paymentReference)
                .orElseThrow(() -> new NotFoundException("No purchase with payment reference: " + paymentReference));
        purchase.cancel();
        return purchase;
    }

    /**
     * The one access rule: admins see everything, others need a PAID purchase or year pass.
     */
    private boolean hasAccess(Account account, Video video) {
        return account.getRole() == Role.ADMIN
                || isOwnVideo(account, video)
                || purchaseRepository.existsByAccountAndVideoAndStatus(account, video, PurchaseStatus.PAID)
                || purchaseRepository.existsByAccountAndEventAndStatus(account, video.getEvent(), PurchaseStatus.PAID);
    }

    /**
     * True if the account belongs to one of the video's speakers (decided by PO: speakers watch their own talks for free).
     */
    private boolean isOwnVideo(Account account, Video video) {
        Speaker speaker = account.getSpeaker();
        return speaker != null && video.getSpeakers().stream()
                .anyMatch(videoSpeaker -> speaker.getId().equals(videoSpeaker.getId()));
    }


    private Account findAccount(String email) {
        return accountRepository.findByEmail(Account.normalizeEmail(email))
                .orElseThrow(() -> new NotFoundException("Account not found: " + email));
    }

    private Video findVideo(Long videoId) {
        return videoRepository.findById(videoId)
                .orElseThrow(() -> new NotFoundException("Video not found: " + videoId));
    }


    @Override
    @Transactional(readOnly = true)
    public Purchase getPendingPurchase(String email, String paymentReference) {
        Purchase purchase = purchaseRepository.findByPaymentReference(paymentReference)
                .orElseThrow(() -> new NotFoundException("No purchase with payment reference: " + paymentReference));
        // Same message as above, so a stranger cannot tell "does not exist" from "not yours"
        if (!purchase.getAccount().getEmail().equals(Account.normalizeEmail(email))) {
            throw new NotFoundException("No purchase with payment reference: " + paymentReference);
        }
        return purchase;
    }

}
