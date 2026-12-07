package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.AccountOverview;
import com.example.livestreambackend.dto.AdminClaimRow;
import com.example.livestreambackend.dto.ClaimState;
import com.example.livestreambackend.dto.MyTalks;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.Speaker;

import java.util.List;

/**
 * The link between an account and a speaker profile, so a speaker can see "Mine foredrag"
 * (user stories B and C in doc/user-stories/mine-foredrag.md).
 * <p>
 * An account is linked in one of two ways, never by name:
 * <ul>
 *     <li>automatically, when a verified account has the same e-mail as the speaker profile, or</li>
 *     <li>by the admin approving the user's "Gør krav på profilen" request.</li>
 * </ul>
 * A linked speaker watches their own videos for free (see {@code PurchaseService}).
 */
public interface SpeakerAccountService {

    /**
     * Links the account to the speaker profile with the same e-mail, if the e-mail is verified,
     * the account is not linked yet, and the profile does not belong to another account. Otherwise nothing happens.
     */
    void linkIfEmailMatches(Account account);

    /**
     * Called when the admin has given a speaker an e-mail: links the verified account with that e-mail, if any.
     */
    void linkIfAccountExists(Speaker speaker);

    /**
     * The "Mine foredrag" page for the logged-in user.
     *
     * @throws com.example.livestreambackend.exception.NotFoundException if the account does not exist
     */
    MyTalks getMyTalks(String email);

    /**
     * The "Min konto" page for the logged-in user.
     *
     * @throws com.example.livestreambackend.exception.NotFoundException if the account does not exist
     */
    AccountOverview getAccountOverview(String email);

    /**
     * What the speaker profile page shows about "Gør krav på profilen" for the visitor (null e-mail = guest).
     */
    ClaimState getClaimState(String email, Long speakerId);

    /**
     * Sends a "Gør krav på profilen" request to the admin.
     *
     * @throws com.example.livestreambackend.exception.SpeakerClaimException if the request is not allowed (the message says why)
     * @throws com.example.livestreambackend.exception.NotFoundException     if the account or speaker does not exist
     */
    void requestClaim(String email, Long speakerId, String message);

    /**
     * The requests that wait for the admin, oldest first.
     */
    List<AdminClaimRow> getPendingClaims();

    long countPendingClaims();

    /**
     * Approves the request: the account is linked to the speaker, and the speaker gets the account's e-mail if it had none.
     * The user gets a mail.
     *
     * @throws com.example.livestreambackend.exception.SpeakerClaimException if the profile or account is already linked
     * @throws com.example.livestreambackend.exception.NotFoundException     if the request does not exist
     * @throws IllegalStateException                                         if the request is not pending
     */
    void approveClaim(Long claimId);

    /**
     * Rejects the request. The user gets a mail.
     *
     * @throws com.example.livestreambackend.exception.NotFoundException if the request does not exist
     * @throws IllegalStateException                                     if the request is not pending
     */
    void rejectClaim(Long claimId);

    /**
     * Removes the link between the speaker profile and its account (admin). Does nothing if it has none.
     */
    void unlinkSpeaker(Long speakerId);
}
