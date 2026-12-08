package com.example.livestreambackend.mail;

import com.example.livestreambackend.service.PurchasePaidEvent;
import com.example.livestreambackend.service.ReceiptService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Sends the receipt when a purchase has become PAID.
 * <p>
 * {@link TransactionalEventListener} runs only after the payment has been saved (after commit),
 * so no receipt is sent for a payment that was rolled back. A mail error is logged but does not
 * undo the payment: the customer has paid and has access, even if the mail fails.
 */
@Component
public class ReceiptMailListener {

    private static final Logger log = LoggerFactory.getLogger(ReceiptMailListener.class);

    private final ReceiptService receiptService;

    public ReceiptMailListener(ReceiptService receiptService) {
        this.receiptService = receiptService;
    }

    @TransactionalEventListener
    public void onPurchasePaid(PurchasePaidEvent event) {
        try {
            receiptService.sendReceipt(event.purchaseId());
        } catch (RuntimeException e) {
            log.error("Could not send receipt for purchase {}", event.purchaseId(), e);
        }
    }
}
