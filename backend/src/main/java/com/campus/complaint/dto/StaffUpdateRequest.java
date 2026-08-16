package com.campus.complaint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StaffUpdateRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100)
        String name,

        @Size(max = 20)
        String phone,

        Long departmentId,

        @Size(max = 100)
        String designation,

        Boolean active
) {
}
