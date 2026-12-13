package com.placementprep.exception;

/**
 * Thrown when a requested entity (User, Company, Experience, Question, etc.) is not found.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
