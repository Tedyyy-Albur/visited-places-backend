package com.visitedplaces.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when an attempt is made to create a resource that already exists,
 * violating a uniqueness constraint.
 *
 * Maps to HTTP 409 Conflict.
 *
 * Examples:
 * - Registering a user with an email that is already taken
 * - Creating a brand with a name that already exists
 */
public class DuplicateResourceException extends BusinessException {

    public DuplicateResourceException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
