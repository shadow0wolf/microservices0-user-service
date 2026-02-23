package com.example.userservice.exception;

/**
 * Custom exception improves clarity.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}