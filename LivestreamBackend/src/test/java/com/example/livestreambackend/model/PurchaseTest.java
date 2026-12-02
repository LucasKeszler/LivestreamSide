package com.example.livestreambackend.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests the purchase state machine (doc/state-machine-purchase.png):
 * one test per arrow, plus the most important illegal transitions.
 */
class PurchaseTest {

    private Purchase purchase;

    @BeforeEach
    void setUp() {
        Account account = new Account("mads@example.com", "Mads", "hashed", Role.USER);
        Event event = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);
        Video video = new Video("Klimadebat", "Debat om klima", 60, new BigDecimal("49.00"), null, event, "vid-123");
        purchase = Purchase.ofVideo(account, video);
    }

    @Test
    void newPurchase_startsPendingWithoutReference() {
        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.PENDING);
        assertThat(purchase.getPaymentReference()).isNull();
        assertThat(purchase.isPaid()).isFalse();
    }

    // ---------- Legal transitions (the arrows) ----------

    @Test
    void pendingToPaid() {
        purchase.attachPaymentReference("ref-1");
        purchase.markAsPaid();

        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.PAID);
        assertThat(purchase.isPaid()).isTrue();
    }

    @Test
    void pendingToExpired() {
        purchase.expire();

        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.EXPIRED);
    }

    @Test
    void pendingToCancelled() {
        purchase.cancel();

        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.CANCELLED);
    }

    @Test
    void paidToRefunded() {
        purchase.attachPaymentReference("ref-1");
        purchase.markAsPaid();
        purchase.refund();

        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.REFUNDED);
        assertThat(purchase.isPaid()).isFalse();
    }

    // ---------- Illegal transitions: rejected, status unchanged ----------

    @Test
    void markAsPaid_withoutReference_isRejected() {
        assertThatThrownBy(() -> purchase.markAsPaid())
                .isInstanceOf(IllegalStateException.class);
        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.PENDING);
    }

    @Test
    void cancelledPurchase_cannotBePaid() {
        purchase.attachPaymentReference("ref-1");
        purchase.cancel();

        assertThatThrownBy(() -> purchase.markAsPaid())
                .isInstanceOf(IllegalStateException.class);
        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.CANCELLED);
    }

    @Test
    void pendingPurchase_cannotBeRefunded() {
        assertThatThrownBy(() -> purchase.refund())
                .isInstanceOf(IllegalStateException.class);
        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.PENDING);
    }

    @Test
    void paidPurchase_cannotBeCancelled() {
        purchase.attachPaymentReference("ref-1");
        purchase.markAsPaid();

        assertThatThrownBy(() -> purchase.cancel())
                .isInstanceOf(IllegalStateException.class);
        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.PAID);
    }

    @Test
    void paymentReference_cannotBeChangedAfterPayment() {
        purchase.attachPaymentReference("ref-1");
        purchase.markAsPaid();

        assertThatThrownBy(() -> purchase.attachPaymentReference("ref-2"))
                .isInstanceOf(IllegalStateException.class);
        assertThat(purchase.getPaymentReference()).isEqualTo("ref-1");
    }
}
