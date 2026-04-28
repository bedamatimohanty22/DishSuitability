package com.example.dish.model;

import java.util.List;

/**
 * Standardised error response body.
 */
public record ErrorResponse(int status, String error, List<String> messages) {

    /** Convenience constructor for a single message. */
    public ErrorResponse(int status, String error, String message) {
        this(status, error, List.of(message));
    }
}
