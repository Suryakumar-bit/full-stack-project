package com.campus.complaint.exception;

/**
 * Thrown for invalid business rules (bad transitions, duplicates,
 * forbidden actions). Maps to HTTP 400.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
