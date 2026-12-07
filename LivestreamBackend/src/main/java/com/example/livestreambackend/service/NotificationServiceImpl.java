package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.NotificationRow;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Notification;
import com.example.livestreambackend.model.Purchase;
import com.example.livestreambackend.model.PurchaseType;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.NotificationRepository;
import com.example.livestreambackend.repository.PurchaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Locale DANISH = Locale.forLanguageTag("da-DK");

    private final NotificationRepository notificationRepository;
    private final PurchaseRepository purchaseRepository;
    private final Clock clock;

    @Autowired
    public NotificationServiceImpl(NotificationRepository notificationRepository, PurchaseRepository purchaseRepository) {
        this(notificationRepository, purchaseRepository, Clock.systemDefaultZone());
    }

    /**
     * For tests, so the time can be controlled.
     */
    NotificationServiceImpl(NotificationRepository notificationRepository, PurchaseRepository purchaseRepository,
                            Clock clock) {
        this.notificationRepository = notificationRepository;
        this.purchaseRepository = purchaseRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void notify(Account account, String title, String message, String link) {
        notificationRepository.save(new Notification(account, title, message, link, LocalDateTime.now(clock)));
    }

    /**
     * Runs in its own transaction, because it is called after the payment's transaction has committed
     * (otherwise the notification would not be saved).
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void notifyPurchasePaid(Long purchaseId) {
        Purchase purchase = purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new NotFoundException("Purchase not found: " + purchaseId));
        if (!purchase.isPaid()) {
            throw new IllegalStateException("Only PAID purchases give a notification, but status was " + purchase.getStatus());
        }

        String amount = String.format(DANISH, "%,.2f kr.", purchase.getAmount());
        String title;
        String message;
        String link;
        if (purchase.getType() == PurchaseType.YEAR_PASS) {
            Event event = purchase.getEvent();
            title = "Tak for dit årspas";
            message = "Du har købt årspas til %s. Du kan nu se alle videoer fra %d – også dem, der lægges op senere. Du betalte %s inkl. moms, og kvitteringen er sendt til din e-mail."
                    .formatted(event.getTitle(), event.getYear(), amount);
            link = "/?year=" + event.getYear();
        } else {
            Video video = purchase.getVideo();
            title = "Tak for dit køb";
            message = "Du har købt adgang til videoen \"%s\". Du betalte %s inkl. moms, og kvitteringen er sendt til din e-mail."
                    .formatted(video.getTitle(), amount);
            link = "/videos/" + video.getId() + "/watch";
        }
        notificationRepository.save(new Notification(purchase.getAccount(), title, message, link, LocalDateTime.now(clock)));
    }

    @Override
    @Transactional
    public List<NotificationRow> openNotifications(String email) {
        LocalDateTime now = LocalDateTime.now(clock);
        List<Notification> notifications = notificationRepository.findByAccountEmailOrderByCreatedAtDescIdDesc(
                Account.normalizeEmail(email));

        // Make the rows first, so they still show which ones were unread
        List<NotificationRow> rows = notifications.stream()
                .map(n -> new NotificationRow(n.getTitle(), n.getMessage(), n.getLink(), n.getCreatedAt(), !n.isRead(), now))
                .toList();
        // Saved automatically at the end of the transaction (dirty checking)
        notifications.forEach(n -> n.markAsRead(now));
        return rows;
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread(String email) {
        if (email == null) {
            return 0;
        }
        return notificationRepository.countByAccountEmailAndReadAtIsNull(Account.normalizeEmail(email));
    }
}
