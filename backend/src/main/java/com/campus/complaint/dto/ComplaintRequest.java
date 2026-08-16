package com.campus.complaint.dto;

import com.campus.complaint.entity.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Complaint creation payload (sent as a multipart JSON part together
 * with optional image files).
 */
public record ComplaintRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must be under 200 characters")
        String title,

        @NotBlank(message = "Description is required")
        String description,

        @NotBlank(message = "Location is required")
        @Size(max = 200)
        String location,

        @NotNull(message = "Priority is required")
        Priority priority,

        @NotNull(message = "Category is required")
        Long categoryId
) {
}
