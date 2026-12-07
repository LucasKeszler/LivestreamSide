package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.Receipt;

/**
 * Builds and sends the receipt for a paid purchase (issue #15).
 */
public interface ReceiptService {

    /**
     * Builds the receipt for a purchase.
     *
     * @throws com.example.livestreambackend.exception.NotFoundException if the purchase does not exist
     * @throws IllegalStateException                                     if the purchase is not PAID, because only real purchases get a receipt
     */
    Receipt createReceipt(Long purchaseId);

    /**
     * Builds the receipt and e-mails it to the customer who made the purchase.
     * Called automatically when a purchase becomes PAID (see {@link PurchasePaidEvent}).
     */
    void sendReceipt(Long purchaseId);
}
