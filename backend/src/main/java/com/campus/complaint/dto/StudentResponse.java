package com.campus.complaint.dto;

import com.campus.complaint.entity.Student;

import java.time.LocalDateTime;

public record StudentResponse(
        Long id,
        Long userId,
        String name,
        String email,
        String phone,
        String studentId,
        String department,
        String year,
        boolean active,
        LocalDateTime createdAt,
        long complaintsCount
) {

    public static StudentResponse from(Student student, long complaintsCount) {
        return new StudentResponse(
                student.getId(),
                student.getUser().getId(),
                student.getUser().getName(),
                student.getUser().getEmail(),
                student.getUser().getPhone(),
                student.getStudentId(),
                student.getDepartment(),
                student.getYear(),
                student.getUser().isActive(),
                student.getCreatedAt(),
                complaintsCount);
    }
}
