package com.example.livestreambackend.exception;

/**
 * Thrown when the admin gives a speaker an e-mail that another speaker already has.
 */
public class SpeakerEmailInUseException extends RuntimeException {

    public SpeakerEmailInUseException(String message) {
        super(message);
    }
}
