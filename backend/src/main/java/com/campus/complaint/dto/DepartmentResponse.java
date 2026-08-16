package com.campus.complaint.dto;

import com.campus.complaint.entity.Department;

public record DepartmentResponse(Long id, String name, String description, long staffCount) {

    public static DepartmentResponse from(Department d, long staffCount) {
        return new DepartmentResponse(d.getId(), d.getName(), d.getDescription(), staffCount);
    }
}
