package com.campus.complaint.dto;

/**
 * Payload for assigning a complaint to a staff member
 * (optionally also overriding the department).
 */
public record AssignRequest(
        Long staffId,
        Long departmentId
) {
}
