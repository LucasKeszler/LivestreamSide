package com.example.livestreambackend.service;

/**
 * Published by {@link PurchaseService#confirmPurchase} when a purchase becomes PAID.
 * <p>
 * The purchase service does not know who reacts to it (today: the receipt mail and the notification),
 * so new reactions can be added without changing the purchase flow.
 * Only the id is sent, because listeners run after the transaction and load fresh data themselves.
 */
public record PurchasePaidEvent(Long purchaseId) {
}
