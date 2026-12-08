package com.example.livestreambackend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when something that was asked for by id (or email) does not exist.
 * <p>
 * {@code @ResponseStatus} makes Spring answer 404 Not Found everywhere this is thrown,
 * so controllers do not each need their own handler. A controller can still show its own
 * page with a local {@code @ExceptionHandler} (see CheckoutController), which takes precedence.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
