package com.visitedplaces.exception;

import org.springframework.http.HttpStatus;

/**
 * Base exception for all business rule violations in the application.
 *
 * Responsibilities:
 * - Acts as the root of the custom exception hierarchy.
 * - Carries an HttpStatus so each subclass controls its own HTTP response code.
 *
 * Design decision: Using a base class rather than separate unrelated exceptions
 * allows the GlobalExceptionHandler to catch all business errors in one handler
 * while still being able to distinguish specific subtypes when needed.
 */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
