package com.campusconnect.exception;

/**
 * Exception for unauthorized access (401).
 */
public class UnauthorizedException extends RuntimeException {
    
    public UnauthorizedException(String message) {
        super(message);
    }
}
