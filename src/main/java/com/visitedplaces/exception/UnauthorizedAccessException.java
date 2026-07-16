package com.visitedplaces.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when an authenticated user attempts to access or modify a resource
 * that belongs to another user.
 *
 * Maps to HTTP 403 Forbidden.
 *
 * Note: In most cases this is handled at the repository level by always
 * filtering by the authenticated user. This exception serves as a safety net
 * for cases where the ownership check is explicit at the service level.
 */
public class UnauthorizedAccessException extends BusinessException {

    public UnauthorizedAccessException() {
        super("You do not have permission to access this resource", HttpStatus.FORBIDDEN);
    }

    public UnauthorizedAccessException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
