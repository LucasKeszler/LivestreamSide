package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.VideoAccess;
import com.example.livestreambackend.exception.AlreadyPurchasedException;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.Purchase;

import java.util.List;

/**
 * The contract for buying videos and year passes, and for checking who may watch what.
 * <p>
 * Accounts are identified by email, because that is the username Spring Security
 * gives us for the logged-in user (see AccountUserDetailsService).
 * <p>
 * Buying happens in two steps, following the purchase state machine:
 * <ol>
 *   <li>{@link #buyVideo} or {@link #buyYearPass} creates a PENDING purchase and starts the payment
 *       with the payment provider.</li>
 *   <li>When the payment is completed or cancelled, {@link #confirmPurchase} or {@link #cancelPurchase}
 *       is called with the payment reference.</li>
 * </ol>
 * Only PAID purchases give access.
 */
public interface PurchaseService {

    /**
     * Starts the purchase of a single video.
     * <p>
     * If the account already has an unfinished (PENDING) purchase of the video, that purchase is
     * returned instead of creating a new one. Otherwise a new PENDING purchase is created, the payment
     * is started, and the provider's payment reference is stored on the purchase.
     *
     * @return the PENDING purchase that the customer must now pay
     * @throws NotFoundException         if the account or video does not exist
     * @throws AlreadyPurchasedException if the account has already paid for the video
     *                                   or has a paid year pass that covers it
     */
    Purchase buyVideo(String email, Long videoId);

    /**
     * Starts the purchase of a year pass, which gives access to every video in the event,
     * including videos added later.
     * <p>
     * Works like {@link #buyVideo}: an unfinished (PENDING) year pass for the event is continued,
     * otherwise a new one is created and the payment is started.
     *
     * @return the PENDING purchase that the customer must now pay
     * @throws NotFoundException         if the account or event does not exist
     * @throws AlreadyPurchasedException if the account already has a paid year pass for the event
     */
    Purchase buyYearPass(String email, Long eventId);

    /**
     * True if the account may watch the video: it is an ADMIN (admins watch everything for free),
     * it has a PAID purchase of the video itself, or a PAID year pass for the video's event.
     *
     * @throws NotFoundException if the account or video does not exist
     */
    boolean hasAccessToVideo(String email, Long videoId);

    /**
     * Everything the user may watch, in one lookup, so the catalog can show "Se video" on videos the user
     * already has access to. Uses the same rule as {@link #hasAccessToVideo}.
     *
     * @param email the logged-in user's e-mail, or null for a guest (who has access to nothing)
     */
    VideoAccess getVideoAccess(String email);

    /**
     * The account's PAID and REFUNDED purchases, newest first (for the "My purchases" page).
     * Cancelled and expired attempts are not included.
     *
     * @throws NotFoundException if the account does not exist
     */
    List<Purchase> getPurchases(String email);

    /**
     * Marks the purchase with the given payment reference as PAID, which gives the customer access.
     * Called when the payment provider (or the test payment page) reports that the payment was completed.
     *
     * @return the PAID purchase
     * @throws NotFoundException     if no purchase has the payment reference
     * @throws IllegalStateException if the purchase is not PENDING
     */
    Purchase confirmPurchase(String paymentReference);

    /**
     * Marks the purchase with the given payment reference as CANCELLED.
     * Called when the customer cancels the payment. The purchase is kept as history,
     * and the customer can start a new purchase afterwards.
     *
     * @return the CANCELLED purchase
     * @throws NotFoundException     if no purchase has the payment reference
     * @throws IllegalStateException if the purchase is not PENDING
     */
    Purchase cancelPurchase(String paymentReference);

    /**
     * Finds a purchase for the test payment page, but only if it belongs to the given account.
     * <p>
     * The purchase is returned whatever its status. The page itself shows the pay/cancel buttons
     * only while the purchase is PENDING, so a customer who comes back after paying sees a message
     * instead of an error. The status rules are still enforced by {@link #confirmPurchase} and
     * {@link #cancelPurchase}.
     * <p>
     * If the purchase belongs to someone else, the same NotFoundException is thrown as when it does
     * not exist, so the response does not reveal that the reference is valid.
     *
     * @return the purchase with the given payment reference
     * @throws NotFoundException if no purchase has the reference, or it belongs to another account
     */
    Purchase getPendingPurchase(String email, String paymentReference);
}