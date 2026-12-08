package com.example.livestreambackend.service;

import com.example.livestreambackend.exception.InvalidResetTokenException;

/**
 * Lets a customer who has forgotten the password choose a new one via a link sent by e-mail (issue #8).
 */
public interface PasswordResetService {

    /**
     * Sends a reset link to the e-mail, if an account with that e-mail exists.
     * Nothing happens if it does not, and the caller is not told, so the page cannot be used
     * to find out which e-mails have an account. Older unused links for the account stop working.
     */
    void requestReset(String email);

    /**
     * True if the link can still be used (exists, not used and not expired).
     */
    boolean isTokenValid(String token);

    /**
     * Sets a new password and uses up the link.
     *
     * @throws InvalidResetTokenException if the link does not exist, has been used or has expired
     */
    void resetPassword(String token, String newPassword);
}
