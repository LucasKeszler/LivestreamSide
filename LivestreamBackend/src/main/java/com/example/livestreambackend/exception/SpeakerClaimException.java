package com.example.livestreambackend.exception;

/**
 * Thrown when a "Gør krav på profilen" request cannot be sent or approved,
 * e.g. the profile is already linked to another account. The message is Danish and shown to the user.
 */
public class SpeakerClaimException extends RuntimeException {

    public SpeakerClaimException(String message) {
        super(message);
    }
}
