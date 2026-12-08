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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the purchase flow: a purchase starts as PENDING, the payment is started
 * with the PaymentProvider, and only PAID purchases give access.
 * All repositories and the PaymentProvider are mocks, so no database is needed.
 */
class PurchaseServiceImplTest {

    private static final String EMAIL = "mads@example.com";
    private static final String PAYMENT_REFERENCE = "fakePayment_test-123";

    private PurchaseRepository purchaseRepository;
    private AccountRepository accountRepository;
    private VideoRepository videoRepository;
    private EventRepository eventRepository;
    private PaymentProvider paymentProvider;
    private ApplicationEventPublisher eventPublisher;
    private PurchaseService purchaseService;

    private Account account;
    private Event event;
    private Video video;

    @BeforeEach
    void setUp() {
        purchaseRepository = mock(PurchaseRepository.class);
        accountRepository = mock(AccountRepository.class);
        videoRepository = mock(VideoRepository.class);
        eventRepository = mock(EventRepository.class);
        paymentProvider = mock(PaymentProvider.class);
        eventPublisher = mock(ApplicationEventPublisher.class);
        purchaseService = new PurchaseServiceImpl(
                purchaseRepository, accountRepository, videoRepository, eventRepository, paymentProvider,
                eventPublisher);

        account = new Account(EMAIL, "Mads", "hashed", Role.USER);
        event = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);
        video = new Video("Klimadebat", "Debat om klima", 60, new BigDecimal("49.00"), null, event, "vid-123");

        when(accountRepository.findByEmail(EMAIL)).thenReturn(Optional.of(account));
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));
        when(eventRepository.findById(10L)).thenReturn(Optional.of(event));
        // save returns the object it was given, like the real repository does
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(inv -> inv.getArgument(0));
        when(paymentProvider.startPayment(any(Purchase.class))).thenReturn(PAYMENT_REFERENCE);
    }

    /**
     * A purchase with a payment reference, as it looks right after buyVideo.
     */
    private Purchase pendingVideoPurchase(String reference) {
        Purchase purchase = Purchase.ofVideo(account, video);
        purchase.attachPaymentReference(reference);
        return purchase;
    }

    // ---------- buyVideo ----------

    @Test
    void buyVideo_createsPendingPurchaseWithCurrentPrice() {
        Purchase purchase = purchaseService.buyVideo(EMAIL, 1L);

        assertThat(purchase.getType()).isEqualTo(PurchaseType.SINGLE_VIDEO);
        assertThat(purchase.getAccount()).isSameAs(account);
        assertThat(purchase.getVideo()).isSameAs(video);
        assertThat(purchase.getEvent()).isNull();
        assertThat(purchase.getAmount()).isEqualByComparingTo("49.00");
        assertThat(purchase.getPurchasedAt()).isNotNull();
        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.PENDING);
        assertThat(purchase.isPaid()).isFalse();
    }

    @Test
    void buyVideo_startsPaymentAndStoresReference() {
        Purchase purchase = purchaseService.buyVideo(EMAIL, 1L);

        verify(paymentProvider).startPayment(purchase);
        assertThat(purchase.getPaymentReference()).isEqualTo(PAYMENT_REFERENCE);
    }

    @Test
    void buyVideo_normalizesEmailBeforeLookup() {
        purchaseService.buyVideo("  Mads@Example.COM ", 1L);

        verify(accountRepository).findByEmail(EMAIL);
    }

    @Test
    void buyVideo_rejectsVideoAlreadyPaid() {
        when(purchaseRepository.existsByAccountAndVideoAndStatus(account, video, PurchaseStatus.PAID))
                .thenReturn(true);

        assertThatThrownBy(() -> purchaseService.buyVideo(EMAIL, 1L))
                .isInstanceOf(AlreadyPurchasedException.class);
        verify(purchaseRepository, never()).save(any());
        verify(paymentProvider, never()).startPayment(any());
    }

    @Test
    void buyVideo_rejectsVideoCoveredByPaidYearPass() {
        when(purchaseRepository.existsByAccountAndEventAndStatus(account, event, PurchaseStatus.PAID))
                .thenReturn(true);

        assertThatThrownBy(() -> purchaseService.buyVideo(EMAIL, 1L))
                .isInstanceOf(AlreadyPurchasedException.class);
        verify(purchaseRepository, never()).save(any());
    }

    @Test
    void buyVideo_continuesPendingPurchaseInsteadOfCreatingNew() {
        Purchase existing = pendingVideoPurchase("fakePayment_existing");
        when(purchaseRepository.findByAccountAndVideoAndStatus(account, video, PurchaseStatus.PENDING))
                .thenReturn(Optional.of(existing));

        Purchase purchase = purchaseService.buyVideo(EMAIL, 1L);

        assertThat(purchase).isSameAs(existing);
        verify(purchaseRepository, never()).save(any());
        verify(paymentProvider, never()).startPayment(any());
    }

    @Test
    void buyVideo_cancelledPurchaseDoesNotBlockNewPurchase() {
        // Only PAID gives access and only PENDING is continued, so a cancelled attempt is ignored.
        when(purchaseRepository.existsByAccountAndVideoAndStatus(account, video, PurchaseStatus.CANCELLED))
                .thenReturn(true);

        Purchase purchase = purchaseService.buyVideo(EMAIL, 1L);

        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.PENDING);
        verify(purchaseRepository).save(any(Purchase.class));
    }

    @Test
    void buyVideo_unknownVideo_throwsNotFound() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> purchaseService.buyVideo(EMAIL, 99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void buyVideo_unknownAccount_throwsNotFound() {
        assertThatThrownBy(() -> purchaseService.buyVideo("ghost@example.com", 1L))
                .isInstanceOf(NotFoundException.class);
    }

    // ---------- buyYearPass ----------

    @Test
    void buyYearPass_createsPendingYearPassWithEventPrice() {
        Purchase purchase = purchaseService.buyYearPass(EMAIL, 10L);

        assertThat(purchase.getType()).isEqualTo(PurchaseType.YEAR_PASS);
        assertThat(purchase.getEvent()).isSameAs(event);
        assertThat(purchase.getVideo()).isNull();
        assertThat(purchase.getAmount()).isEqualByComparingTo("299.00");
        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.PENDING);
        assertThat(purchase.getPaymentReference()).isEqualTo(PAYMENT_REFERENCE);
    }

    @Test
    void buyYearPass_rejectsSecondPaidYearPassForSameEvent() {
        when(purchaseRepository.existsByAccountAndEventAndStatus(account, event, PurchaseStatus.PAID))
                .thenReturn(true);

        assertThatThrownBy(() -> purchaseService.buyYearPass(EMAIL, 10L))
                .isInstanceOf(AlreadyPurchasedException.class);
        verify(purchaseRepository, never()).save(any());
    }

    @Test
    void buyYearPass_continuesPendingYearPassInsteadOfCreatingNew() {
        Purchase existing = Purchase.ofYearPass(account, event);
        existing.attachPaymentReference("fakePayment_existing");
        when(purchaseRepository.findByAccountAndEventAndStatus(account, event, PurchaseStatus.PENDING))
                .thenReturn(Optional.of(existing));

        Purchase purchase = purchaseService.buyYearPass(EMAIL, 10L);

        assertThat(purchase).isSameAs(existing);
        verify(purchaseRepository, never()).save(any());
        verify(paymentProvider, never()).startPayment(any());
    }

    @Test
    void buyYearPass_unknownEvent_throwsNotFound() {
        when(eventRepository.findById(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> purchaseService.buyYearPass(EMAIL, 77L))
                .isInstanceOf(NotFoundException.class);
    }

    // ---------- hasAccessToVideo ----------

    @Test
    void hasAccess_falseWhenNothingPaid() {
        assertThat(purchaseService.hasAccessToVideo(EMAIL, 1L)).isFalse();
    }

    @Test
    void hasAccess_trueWhenVideoPaid() {
        when(purchaseRepository.existsByAccountAndVideoAndStatus(account, video, PurchaseStatus.PAID))
                .thenReturn(true);

        assertThat(purchaseService.hasAccessToVideo(EMAIL, 1L)).isTrue();
    }

    @Test
    void hasAccess_trueWhenYearPassForVideosEventPaid() {
        when(purchaseRepository.existsByAccountAndEventAndStatus(account, event, PurchaseStatus.PAID))
                .thenReturn(true);

        assertThat(purchaseService.hasAccessToVideo(EMAIL, 1L)).isTrue();
    }

    @Test
    void hasAccess_falseWhenPurchaseIsOnlyPending() {
        when(purchaseRepository.existsByAccountAndVideoAndStatus(account, video, PurchaseStatus.PENDING))
                .thenReturn(true);

        assertThat(purchaseService.hasAccessToVideo(EMAIL, 1L)).isFalse();
    }

    // ---------- speaker's own videos ("Mine foredrag") ----------

    private Speaker linkAccountToSpeakerOfTheVideo() {
        Speaker speaker = new Speaker("Mads Taler");
        ReflectionTestUtils.setField(speaker, "id", 4L);
        video.addSpeaker(speaker);
        account.markEmailVerified(java.time.LocalDateTime.of(2026, 12, 1, 9, 0));
        account.linkToSpeaker(speaker);
        return speaker;
    }

    @Test
    void linkedSpeaker_watchesOwnVideoForFree() {
        linkAccountToSpeakerOfTheVideo();

        assertThat(purchaseService.hasAccessToVideo(EMAIL, 1L)).isTrue();
    }

    @Test
    void linkedSpeaker_cannotBuyOwnVideo() {
        linkAccountToSpeakerOfTheVideo();

        assertThatThrownBy(() -> purchaseService.buyVideo(EMAIL, 1L))
                .isInstanceOf(AlreadyPurchasedException.class);
        verify(purchaseRepository, never()).save(any());
    }

    @Test
    void linkedSpeaker_hasNoFreeAccessToOtherSpeakersVideos() {
        Speaker other = new Speaker("Anden Taler");
        ReflectionTestUtils.setField(other, "id", 8L);
        account.markEmailVerified(java.time.LocalDateTime.of(2026, 12, 1, 9, 0));
        account.linkToSpeaker(other);

        assertThat(purchaseService.hasAccessToVideo(EMAIL, 1L)).isFalse();
    }

    @Test
    void getVideoAccess_includesTheSpeakersOwnVideos() {
        Speaker speaker = linkAccountToSpeakerOfTheVideo();
        ReflectionTestUtils.setField(video, "id", 1L);
        when(videoRepository.findDistinctBySpeakersId(speaker.getId())).thenReturn(List.of(video));

        VideoAccess access = purchaseService.getVideoAccess(EMAIL);

        assertThat(access.isOwnVideo(1L)).isTrue();
        assertThat(access.canWatch(1L, 10L)).isTrue();
    }


    @Test
    void admin_hasAccessToEveryVideoWithoutBuying() {
        Account admin = new Account("admin@folkemoedet.dk", "Admin", "hashed", Role.ADMIN);
        when(accountRepository.findByEmail("admin@folkemoedet.dk")).thenReturn(Optional.of(admin));

        assertThat(purchaseService.hasAccessToVideo("admin@folkemoedet.dk", 1L)).isTrue();
    }

    @Test
    void admin_cannotBuyVideoOrYearPass() {
        Account admin = new Account("admin@folkemoedet.dk", "Admin", "hashed", Role.ADMIN);
        when(accountRepository.findByEmail("admin@folkemoedet.dk")).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> purchaseService.buyVideo("admin@folkemoedet.dk", 1L))
                .isInstanceOf(AlreadyPurchasedException.class);
        assertThatThrownBy(() -> purchaseService.buyYearPass("admin@folkemoedet.dk", 10L))
                .isInstanceOf(AlreadyPurchasedException.class);
        verify(purchaseRepository, never()).save(any());
        verifyNoInteractions(paymentProvider);
    }

    // ---------- getVideoAccess ----------

    @Test
    void getVideoAccess_listsPaidVideosAndYearPasses() {
        ReflectionTestUtils.setField(video, "id", 1L);
        ReflectionTestUtils.setField(event, "id", 10L);
        Purchase videoPurchase = pendingVideoPurchase("ref-video");
        videoPurchase.markAsPaid();
        Purchase yearPass = Purchase.ofYearPass(account, event);
        yearPass.attachPaymentReference("ref-pass");
        yearPass.markAsPaid();
        when(purchaseRepository.findByAccountAndStatusInOrderByPurchasedAtDesc(account, List.of(PurchaseStatus.PAID)))
                .thenReturn(List.of(videoPurchase, yearPass));

        VideoAccess access = purchaseService.getVideoAccess(EMAIL);

        assertThat(access.canWatch(1L, 99L)).isTrue();      // bought the video itself
        assertThat(access.canWatch(2L, 10L)).isTrue();      // other video, same year: year pass
        assertThat(access.canWatch(3L, 99L)).isFalse();     // other year, not bought
        assertThat(access.hasYearPass(10L)).isTrue();
        assertThat(access.isAdmin()).isFalse();
    }

    @Test
    void getVideoAccess_onlyAsksForPaidPurchases() {
        purchaseService.getVideoAccess(EMAIL);

        verify(purchaseRepository).findByAccountAndStatusInOrderByPurchasedAtDesc(account, List.of(PurchaseStatus.PAID));
    }

    @Test
    void getVideoAccess_admin_canWatchEverything() {
        Account admin = new Account("admin@folkemoedet.dk", "Admin", "hashed", Role.ADMIN);
        when(accountRepository.findByEmail("admin@folkemoedet.dk")).thenReturn(Optional.of(admin));

        VideoAccess access = purchaseService.getVideoAccess("admin@folkemoedet.dk");

        assertThat(access.isAdmin()).isTrue();
        assertThat(access.canWatch(123L, 456L)).isTrue();
    }

    @Test
    void getVideoAccess_guest_hasNoAccess() {
        VideoAccess access = purchaseService.getVideoAccess(null);

        assertThat(access.canWatch(1L, 10L)).isFalse();
        verifyNoInteractions(purchaseRepository);
    }

    // ---------- confirmPurchase ----------

    @Test
    void confirmPurchase_marksPendingPurchaseAsPaid() {
        Purchase purchase = pendingVideoPurchase(PAYMENT_REFERENCE);
        when(purchaseRepository.findByPaymentReference(PAYMENT_REFERENCE)).thenReturn(Optional.of(purchase));

        Purchase result = purchaseService.confirmPurchase(PAYMENT_REFERENCE);

        assertThat(result.getStatus()).isEqualTo(PurchaseStatus.PAID);
        assertThat(result.isPaid()).isTrue();
    }

    @Test
    void confirmPurchase_publishesPurchasePaidEvent_soTheReceiptIsSent() {
        Purchase purchase = pendingVideoPurchase(PAYMENT_REFERENCE);
        when(purchaseRepository.findByPaymentReference(PAYMENT_REFERENCE)).thenReturn(Optional.of(purchase));

        purchaseService.confirmPurchase(PAYMENT_REFERENCE);

        verify(eventPublisher).publishEvent(new PurchasePaidEvent(purchase.getId()));
    }

    @Test
    void confirmPurchase_rejected_publishesNoEvent() {
        Purchase purchase = pendingVideoPurchase(PAYMENT_REFERENCE);
        purchase.cancel();
        when(purchaseRepository.findByPaymentReference(PAYMENT_REFERENCE)).thenReturn(Optional.of(purchase));

        catchThrowable(() -> purchaseService.confirmPurchase(PAYMENT_REFERENCE));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void confirmPurchase_unknownReference_throwsNotFound() {
        when(purchaseRepository.findByPaymentReference("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> purchaseService.confirmPurchase("unknown"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void confirmPurchase_cancelledPurchase_isRejectedAndKeepsStatus() {
        Purchase purchase = pendingVideoPurchase(PAYMENT_REFERENCE);
        purchase.cancel();
        when(purchaseRepository.findByPaymentReference(PAYMENT_REFERENCE)).thenReturn(Optional.of(purchase));

        assertThatThrownBy(() -> purchaseService.confirmPurchase(PAYMENT_REFERENCE))
                .isInstanceOf(IllegalStateException.class);
        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.CANCELLED);
    }

    // ---------- cancelPurchase ----------

    @Test
    void cancelPurchase_marksPendingPurchaseAsCancelled() {
        Purchase purchase = pendingVideoPurchase(PAYMENT_REFERENCE);
        when(purchaseRepository.findByPaymentReference(PAYMENT_REFERENCE)).thenReturn(Optional.of(purchase));

        Purchase result = purchaseService.cancelPurchase(PAYMENT_REFERENCE);
        verifyNoInteractions(eventPublisher);

        assertThat(result.getStatus()).isEqualTo(PurchaseStatus.CANCELLED);
        assertThat(result.getPaymentReference()).isEqualTo(PAYMENT_REFERENCE); // kept as history
    }

    @Test
    void cancelPurchase_paidPurchase_isRejectedAndKeepsStatus() {
        Purchase purchase = pendingVideoPurchase(PAYMENT_REFERENCE);
        purchase.markAsPaid();
        when(purchaseRepository.findByPaymentReference(PAYMENT_REFERENCE)).thenReturn(Optional.of(purchase));

        assertThatThrownBy(() -> purchaseService.cancelPurchase(PAYMENT_REFERENCE))
                .isInstanceOf(IllegalStateException.class);
        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.PAID);
    }

    // ---------- getPurchases ----------

    @Test
    void getPurchases_asksOnlyForPaidAndRefunded() {
        Purchase paid = pendingVideoPurchase(PAYMENT_REFERENCE);
        paid.markAsPaid();
        when(purchaseRepository.findByAccountAndStatusInOrderByPurchasedAtDesc(
                account, List.of(PurchaseStatus.PAID, PurchaseStatus.REFUNDED)))
                .thenReturn(List.of(paid));

        assertThat(purchaseService.getPurchases(EMAIL)).containsExactly(paid);
    }

    // ---------- getPendingPurchase ----------

    @Test
    void getPendingPurchase_returnsPurchaseToItsOwner() {
        Purchase purchase = pendingVideoPurchase(PAYMENT_REFERENCE);
        when(purchaseRepository.findByPaymentReference(PAYMENT_REFERENCE)).thenReturn(Optional.of(purchase));

        assertThat(purchaseService.getPendingPurchase(EMAIL, PAYMENT_REFERENCE)).isSameAs(purchase);
    }

    @Test
    void getPendingPurchase_normalizesEmailBeforeOwnerCheck() {
        Purchase purchase = pendingVideoPurchase(PAYMENT_REFERENCE);
        when(purchaseRepository.findByPaymentReference(PAYMENT_REFERENCE)).thenReturn(Optional.of(purchase));

        assertThat(purchaseService.getPendingPurchase("  Mads@Example.com ", PAYMENT_REFERENCE)).isSameAs(purchase);
    }

    @Test
    void getPendingPurchase_otherAccount_throwsSameNotFoundAsUnknownReference() {
        Purchase purchase = pendingVideoPurchase(PAYMENT_REFERENCE);
        when(purchaseRepository.findByPaymentReference(PAYMENT_REFERENCE)).thenReturn(Optional.of(purchase));
        when(purchaseRepository.findByPaymentReference("unknown")).thenReturn(Optional.empty());

        Throwable notYours = catchThrowable(() -> purchaseService.getPendingPurchase("jan@example.com", PAYMENT_REFERENCE));
        Throwable unknown = catchThrowable(() -> purchaseService.getPendingPurchase(EMAIL, "unknown"));

        assertThat(notYours).isInstanceOf(NotFoundException.class);
        assertThat(unknown).isInstanceOf(NotFoundException.class);
        // The message must not reveal whether the reference exists
        assertThat(notYours.getMessage()).doesNotContain("jan@example.com");
        assertThat(notYours.getMessage()).isEqualTo(unknown.getMessage().replace("unknown", PAYMENT_REFERENCE));
    }

    @Test
    void getPendingPurchase_returnsPaidPurchaseToo() {
        Purchase purchase = pendingVideoPurchase(PAYMENT_REFERENCE);
        purchase.markAsPaid();
        when(purchaseRepository.findByPaymentReference(PAYMENT_REFERENCE)).thenReturn(Optional.of(purchase));

        assertThat(purchaseService.getPendingPurchase(EMAIL, PAYMENT_REFERENCE).getStatus())
                .isEqualTo(PurchaseStatus.PAID);
    }

    @Test
    void buyVideo_hiddenVideoCannotBeBought() {
        video.hide();

        assertThatThrownBy(() -> purchaseService.buyVideo(EMAIL, 1L)).isInstanceOf(NotFoundException.class);
        verify(purchaseRepository, never()).save(any());
        verifyNoInteractions(paymentProvider);
    }
}
