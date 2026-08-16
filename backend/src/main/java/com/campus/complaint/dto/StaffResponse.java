package com.campus.complaint.dto;

import com.campus.complaint.entity.Staff;

import java.time.LocalDateTime;

public record StaffResponse(
        Long id,
        Long userId,
        String name,
        String email,
        String phone,
        Long departmentId,
        String departmentName,
        String designation,
        boolean active,
        LocalDateTime createdAt
) {

    public static StaffResponse from(Staff staff) {
        return new StaffResponse(
                staff.getId(),
                staff.getUser().getId(),
                staff.getUser().getName(),
                staff.getUser().getEmail(),
                staff.getUser().getPhone(),
                staff.getDepartment() != null ? staff.getDepartment().getId() : null,
                staff.getDepartment() != null ? staff.getDepartment().getName() : null,
                staff.getDesignation(),
                staff.getUser().isActive(),
                staff.getCreatedAt());
    }
}
