package com.ucunav.backend.exception;

/**
 * Thrown for any request that's well-formed but violates a business rule —
 * e.g. registering with a Student ID that's already taken.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
