package com.campusconnect.exception;

/**
 * Exception for bad request / validation errors (400).
 */
public class BadRequestException extends RuntimeException {
    
    public BadRequestException(String message) {
        super(message);
    }
}
