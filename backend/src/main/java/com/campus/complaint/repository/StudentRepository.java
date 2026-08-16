package com.campus.complaint.repository;

import com.campus.complaint.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUserId(Long userId);

    Optional<Student> findByStudentIdIgnoreCase(String studentId);

    boolean existsByStudentIdIgnoreCase(String studentId);
}
