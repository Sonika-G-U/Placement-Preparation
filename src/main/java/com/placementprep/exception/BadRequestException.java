package com.placementprep.exception;

/**
 * Thrown when client input violates business rules (e.g., duplicate email, invalid state).
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
