package com.example.livestreambackend.service;

import com.example.livestreambackend.model.Account;

/**
 * "Bekræft din e-mail" (user story A in doc/user-stories/mine-foredrag.md).
 * A new account gets a mail with a one-time link; clicking it marks the e-mail as verified.
 * Only a verified account can be linked to a speaker profile ("Mine foredrag").
 */
public interface EmailVerificationService {

    /**
     * Sends a mail with a new verification link. Older unused links stop working.
     * Does nothing if the e-mail is already verified.
     */
    void sendVerification(Account account);

    /**
     * Sends a new link ("Send nyt link"), e.g. from the login page when the e-mail is not verified.
     * Does nothing if no account has the e-mail or it is already verified, so the page answers the same
     * whether the account exists or not.
     */
    void resendVerification(String email);

    /**
     * Verifies the e-mail of the token's account and uses up the token.
     * If a speaker profile has the same e-mail, the account is linked to it.
     *
     * @return true if the token was valid; false if it is unknown, used or expired
     */
    boolean verify(String token);
}
