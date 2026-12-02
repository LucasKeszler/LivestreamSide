package com.example.livestreambackend.repository;

import com.example.livestreambackend.model.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Database access for purchases.
 * <p>
 * A purchase has a status (see {@link PurchaseStatus}), so most queries filter on it:
 * only PAID purchases give access, and only PENDING purchases can be continued.
 */
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    // --- Old queries: ignore status. To be removed once PurchaseServiceImpl no longer uses them. ---

    /** Old: true if any purchase of the video exists, regardless of status. */
    boolean existsByAccountAndVideo(Account account, Video video);

    /** Old: true if any year pass for the event exists, regardless of status. */
    boolean existsByAccountAndEvent(Account account, Event event);

    /** Old: all purchases for the account, regardless of status, newest first. */
    List<Purchase> findByAccountOrderByPurchasedAtDesc(Account account);

    // --- Access ---

    /**
     * True if the account has a purchase of this single video with the given status.
     * Called with PAID to check whether the account may watch the video.
     */
    boolean existsByAccountAndVideoAndStatus(Account account, Video video, PurchaseStatus purchaseStatus);

    /**
     * True if the account has a year pass for this event with the given status.
     * Called with PAID to check whether the account may watch every video in the event.
     */
    boolean existsByAccountAndEventAndStatus(Account account, Event event, PurchaseStatus purchaseStatus);

    // --- Continuing an unfinished purchase ---

    /**
     * The account's purchase of this single video with the given status, if any.
     * Called with PENDING so a customer who clicks "Buy" again continues the same purchase
     * instead of starting a new one.
     */
    Optional<Purchase> findByAccountAndVideoAndStatus(Account account, Video video, PurchaseStatus purchaseStatus);

    /**
     * The account's year pass for this event with the given status, if any.
     * Called with PENDING so a customer who clicks "Buy" again continues the same purchase
     * instead of starting a new one.
     */
    Optional<Purchase> findByAccountAndEventAndStatus(Account account, Event event, PurchaseStatus purchaseStatus);

    // --- Payment ---

    /**
     * The purchase that a payment belongs to.
     * Used when the payment provider (or the test payment page) reports that a payment
     * was completed or cancelled. The reference is unique, so there is at most one match.
     */
    Optional<Purchase> findByPaymentReference(String paymentReference);

    // --- "My purchases" ---

    /**
     * The account's purchases with one of the given statuses, newest first.
     * Called with PAID and REFUNDED for the "My purchases" page, so cancelled and expired
     * attempts are hidden from the customer but kept in the database.
     */
    List<Purchase> findByAccountAndStatusInOrderByPurchasedAtDesc(Account account, Collection<PurchaseStatus> purchaseStatuses);
}