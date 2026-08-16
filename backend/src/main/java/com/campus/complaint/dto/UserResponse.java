package com.campus.complaint.dto;

import com.campus.complaint.entity.User;

import java.time.LocalDateTime;

/**
 * Public user profile (role-aware: includes student or staff details).
 */
public record UserResponse(
        Long id,
        String name,
        String email,
        String phone,
        String role,
        boolean active,
        LocalDateTime createdAt,
        String studentId,
        String department,
        String year,
        String designation
) {

    public static UserResponse fromStudent(User u, String studentId, String department, String year) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getPhone(),
                u.getRole().name(), u.isActive(), u.getCreatedAt(),
                studentId, department, year, null);
    }

    public static UserResponse fromStaff(User u, String designation) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getPhone(),
                u.getRole().name(), u.isActive(), u.getCreatedAt(),
                null, null, null, designation);
    }

    public static UserResponse fromPlain(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getPhone(),
                u.getRole().name(), u.isActive(), u.getCreatedAt(),
                null, null, null, null);
    }
}
