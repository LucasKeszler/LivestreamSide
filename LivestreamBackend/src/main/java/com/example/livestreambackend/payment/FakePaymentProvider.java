package com.example.livestreambackend.payment;

import com.example.livestreambackend.model.Purchase;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Test version of {@link PaymentProvider}, used for the demo until a real provider
 * such as Stripe is connected.
 * <p>
 * It contacts no one and charges nothing. It only returns a unique, made-up reference.
 * The payment is then completed or cancelled from the test payment page,
 * which plays the part of the real provider.
 */
@Component
public class FakePaymentProvider implements PaymentProvider {

    /**
     * Returns a new unique reference such as {@code fakePayment_3f2c...}.
     * The purchase itself is not used, because no real payment is made.
     */
    @Override
    public String startPayment(Purchase purchase) {
        return "fakePayment_" + UUID.randomUUID();
    }
}