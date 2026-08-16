package com.campus.complaint.repository;

import com.campus.complaint.entity.Staff;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StaffRepository extends JpaRepository<Staff, Long> {

    Optional<Staff> findByUserId(Long userId);

    List<Staff> findByDepartmentId(Long departmentId);

    long countByDepartmentId(Long departmentId);
}
