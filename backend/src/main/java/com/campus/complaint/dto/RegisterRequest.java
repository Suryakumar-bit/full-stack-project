package com.campus.complaint.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Student self-registration payload.
 */
public record RegisterRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 150)
        String email,

        @Size(max = 20)
        String phone,

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 72, message = "Password must be 6-72 characters")
        String password,

        @NotBlank(message = "Student ID is required")
        @Size(max = 30)
        String studentId,

        @Size(max = 100)
        String department,

        @Size(max = 20)
        String year
) {
}
