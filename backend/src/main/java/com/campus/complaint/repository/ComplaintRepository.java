package com.campus.complaint.repository;

import com.campus.complaint.entity.Complaint;
import com.campus.complaint.entity.ComplaintStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    Optional<Complaint> findByComplaintNo(String complaintNo);

    List<Complaint> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    Page<Complaint> findByStudentId(Long studentId, Pageable pageable);

    @Query("""
            SELECT c
            FROM Complaint c
            WHERE c.student.id = :studentId
              AND (:status IS NULL OR c.status = :status)
              AND (:priority IS NULL OR c.priority = :priority)
            """)
    Page<Complaint> findByStudentIdFiltered(@Param("studentId") Long studentId,
                                            @Param("status") ComplaintStatus status,
                                            @Param("priority") com.campus.complaint.entity.Priority priority,
                                            Pageable pageable);

    List<Complaint> findByAssignedStaffIdOrderByCreatedAtDesc(Long staffId);

    Page<Complaint> findByAssignedStaffId(Long staffId, Pageable pageable);

    Page<Complaint> findByDepartmentId(Long departmentId, Pageable pageable);

    List<Complaint> findByStatusOrderByCreatedAtDesc(ComplaintStatus status);

    long countByStatus(ComplaintStatus status);

    long countByPriority(com.campus.complaint.entity.Priority priority);

    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    long countByStudentId(Long studentId);

    long countByCategoryId(Long categoryId);

    List<Complaint> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("""
            SELECT c
            FROM Complaint c
            WHERE c.assignedStaff.id = :staffId
              AND (:status IS NULL OR c.status = :status)
              AND (:priority IS NULL OR c.priority = :priority)
            """)
    Page<Complaint> findByAssignedStaffFiltered(@Param("staffId") Long staffId,
                                                @Param("status") ComplaintStatus status,
                                                @Param("priority") com.campus.complaint.entity.Priority priority,
                                                Pageable pageable);

    @Query("""
            SELECT c.category.name, COUNT(c)
            FROM Complaint c
            GROUP BY c.category.name
            ORDER BY COUNT(c) DESC
            """)
    List<Object[]> countGroupByCategory();

    @Query("""
            SELECT c.status, COUNT(c)
            FROM Complaint c
            GROUP BY c.status
            """)
    List<Object[]> countGroupByStatus();

    @Query("""
            SELECT c.department.name, COUNT(c)
            FROM Complaint c
            WHERE c.department IS NOT NULL
            GROUP BY c.department.name
            ORDER BY COUNT(c) DESC
            """)
    List<Object[]> countGroupByDepartment();

    @Query("SELECT COALESCE(AVG(f.rating), 0) FROM Feedback f")
    Double averageRating();

    long countByResolvedAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("""
            SELECT c
            FROM Complaint c
            WHERE (:keyword IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.complaintNo) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:status IS NULL OR c.status = :status)
              AND (:priority IS NULL OR c.priority = :priority)
              AND (:departmentId IS NULL OR c.department.id = :departmentId)
            """)
    Page<Complaint> search(@Param("keyword") String keyword,
                           @Param("status") ComplaintStatus status,
                           @Param("priority") com.campus.complaint.entity.Priority priority,
                           @Param("departmentId") Long departmentId,
                           Pageable pageable);
}
