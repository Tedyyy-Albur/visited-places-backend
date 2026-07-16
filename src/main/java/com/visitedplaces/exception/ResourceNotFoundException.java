package com.visitedplaces.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a requested resource does not exist in the database,
 * or when it exists but does not belong to the authenticated user.
 *
 * Maps to HTTP 404 Not Found.
 *
 * Examples:
 * - Place with ID 42 not found
 * - Brand with ID 99 not found
 * - User with email "x@x.com" not found
 */
public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " with ID " + id + " not found", HttpStatus.NOT_FOUND);
    }

    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
