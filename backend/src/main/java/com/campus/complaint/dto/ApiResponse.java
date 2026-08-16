package com.campus.complaint.dto;

/**
 * Generic envelope for simple success responses.
 */
public record ApiResponse(String message, boolean success) {

    public static ApiResponse ok(String message) {
        return new ApiResponse(message, true);
    }

    public static ApiResponse error(String message) {
        return new ApiResponse(message, false);
    }
}
