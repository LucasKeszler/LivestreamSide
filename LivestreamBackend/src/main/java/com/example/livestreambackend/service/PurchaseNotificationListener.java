package com.example.livestreambackend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Gives the customer a "Tak for dit køb" notification when a purchase has become PAID.
 * <p>
 * Like ReceiptMailListener it runs only after the payment has been saved (after commit). An error is logged
 * but does not undo the payment: the customer has paid and has access, even if the notification fails.
 */
@Component
public class PurchaseNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(PurchaseNotificationListener.class);

    private final NotificationService notificationService;

    public PurchaseNotificationListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @TransactionalEventListener
    public void onPurchasePaid(PurchasePaidEvent event) {
        try {
            notificationService.notifyPurchasePaid(event.purchaseId());
        } catch (RuntimeException e) {
            log.error("Could not create notification for purchase {}", event.purchaseId(), e);
        }
    }
}
