package com.example.livestreambackend.dto;

/**
 * What the speaker profile page shows about "Er det dig? Gør krav på profilen" for the current visitor.
 */
public enum ClaimState {
    /**
     * Nothing is shown: the profile already belongs to someone else, or the visitor is an admin.
     */
    HIDDEN,
    /**
     * A guest: the link asks them to log in first.
     */
    LOGIN_REQUIRED,
    /**
     * Logged in, but the e-mail is not verified yet.
     */
    VERIFY_EMAIL,
    /**
     * The visitor's account is already linked to another speaker.
     */
    ALREADY_SPEAKER,
    /**
     * The visitor has sent a request that waits for the admin.
     */
    PENDING,
    /**
     * This is the visitor's own profile.
     */
    OWN_PROFILE,
    /**
     * The visitor may send a request.
     */
    CAN_CLAIM
}
