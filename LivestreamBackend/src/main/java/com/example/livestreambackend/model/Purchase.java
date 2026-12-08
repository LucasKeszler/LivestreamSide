package com.example.livestreambackend.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A purchase made by an account: either one video or a year pass for one event.
 * <p>
 * Exactly one of {@code video} and {@code event} is set, depending on {@code type}.
 * Use the factory methods {@link #ofVideo} and {@link #ofYearPass} so that rule always holds.
 * <p>
 * The price is copied at the time of purchase, so later price changes on the video
 * or event do not change what the customer actually paid.
 */
@Entity
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "account_id")
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PurchaseType type;

    /**
     * Set when type is SINGLE_VIDEO, otherwise null.
     */
    @ManyToOne
    @JoinColumn(name = "video_id")
    private Video video;

    /**
     * Set when type is YEAR_PASS, otherwise null.
     */
    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime purchasedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PurchaseStatus status;

    @Column(unique = true)
    private String paymentReference;

    protected Purchase() {
    }

    private Purchase(Account account, PurchaseType type, Video video, Event event, BigDecimal amount) {
        this.account = account;
        this.type = type;
        this.video = video;
        this.event = event;
        this.amount = amount;
        this.purchasedAt = LocalDateTime.now();
        this.status = PurchaseStatus.PENDING;
    }

    public void attachPaymentReference(String paymentReference) {
        requireStatus(PurchaseStatus.PENDING);
        this.paymentReference = paymentReference;
    }

    public void expire() {
        requireStatus(PurchaseStatus.PENDING);
        this.status = PurchaseStatus.EXPIRED;
    }

    public void cancel() {
        requireStatus(PurchaseStatus.PENDING);
        this.status = PurchaseStatus.CANCELLED;
    }

    public void refund() {
        requireStatus(PurchaseStatus.PAID);
        this.status = PurchaseStatus.REFUNDED;
    }

    public void markAsPaid() {
        requireStatus(PurchaseStatus.PENDING);
        if (this.paymentReference == null) {
            throw new IllegalStateException("Cannot mark purchase as paid without a payment reference");
        }
        this.status = PurchaseStatus.PAID;
    }

    public static Purchase ofVideo(Account account, Video video) {
        return new Purchase(account, PurchaseType.SINGLE_VIDEO, video, null, video.getPrice());
    }

    public static Purchase ofYearPass(Account account, Event event) {
        return new Purchase(account, PurchaseType.YEAR_PASS, null, event, event.getYearPassPrice());
    }

    public Long getId() {
        return id;
    }

    public Account getAccount() {
        return account;
    }

    public PurchaseType getType() {
        return type;
    }

    public Video getVideo() {
        return video;
    }

    public Event getEvent() {
        return event;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getPurchasedAt() {
        return purchasedAt;
    }

    public PurchaseStatus getStatus() {
        return status;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public boolean isPaid() {
        return status == PurchaseStatus.PAID;
    }

    private void requireStatus(PurchaseStatus expectedStatus) {
        if (status != expectedStatus) {
            throw new IllegalStateException(
                    "Expected status " + expectedStatus + " but was " + status
            );
        }
    }
}
