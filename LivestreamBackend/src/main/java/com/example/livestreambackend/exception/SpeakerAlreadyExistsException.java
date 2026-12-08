package com.example.livestreambackend.exception;

/**
 * Thrown when the admin creates or renames a speaker to a name another speaker already has.
 */
public class SpeakerAlreadyExistsException extends RuntimeException {

    public SpeakerAlreadyExistsException(String message) {
        super(message);
    }
}
