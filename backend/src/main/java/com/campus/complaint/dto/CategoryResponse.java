package com.campus.complaint.dto;

import com.campus.complaint.entity.Category;
import com.campus.complaint.entity.Department;

public record CategoryResponse(Long id, String name, String description) {

    public static CategoryResponse from(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription());
    }
}
