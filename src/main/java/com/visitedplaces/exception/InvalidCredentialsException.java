package com.visitedplaces.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a login attempt fails due to incorrect email or password.
 *
 * Maps to HTTP 401 Unauthorized.
 *
 * Design decision: The message is intentionally generic ("Invalid email or password")
 * to avoid revealing whether the email exists, which would be a security vulnerability.
 */
public class InvalidCredentialsException extends BusinessException {

    public InvalidCredentialsException() {
        super("Invalid email or password", HttpStatus.UNAUTHORIZED);
    }

    public InvalidCredentialsException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }
}
