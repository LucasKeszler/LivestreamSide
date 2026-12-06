package com.example.livestreambackend.exception;

/**
 * Thrown when a password reset link does not exist, has been used or has expired.
 * The three cases get the same message, so the link gives away nothing.
 */
public class InvalidResetTokenException extends RuntimeException {

    public InvalidResetTokenException() {
        super("Linket til at nulstille adgangskoden er ugyldigt eller udløbet");
    }
}
