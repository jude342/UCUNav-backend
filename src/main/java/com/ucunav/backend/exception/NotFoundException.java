package com.ucunav.backend.exception;

/** Thrown when a requested record (building, facility, etc.) doesn't exist. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
