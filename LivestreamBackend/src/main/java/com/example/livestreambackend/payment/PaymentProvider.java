package com.example.livestreambackend.payment;

import com.example.livestreambackend.model.Purchase;

/**
 * Starts payments with a payment provider (for example Stripe).
 * <p>
 * The purchase service only depends on this interface, not on a specific provider,
 * so the provider can be replaced without changing the service
 * (Strategy pattern / Dependency Inversion).
 * <p>
 * Flow: the service creates a PENDING purchase, calls {@link #startPayment},
 * and stores the returned reference with {@code Purchase.attachPaymentReference}.
 * When the payment is later completed or cancelled, the purchase is found again by that reference.
 */
public interface PaymentProvider {

    /**
     * Starts a payment for the purchase.
     *
     * @param purchase the PENDING purchase to be paid; its amount is the price to charge
     * @return the provider's unique reference for this payment, used to find the purchase
     *         when the provider reports that the payment was completed or cancelled
     */
    String startPayment(Purchase purchase);
}