package com.campus.complaint.controller;

import com.campus.complaint.dto.AnalyticsResponse;
import com.campus.complaint.dto.ApiResponse;
import com.campus.complaint.dto.AssignRequest;
import com.campus.complaint.dto.CategoryRequest;
import com.campus.complaint.dto.CategoryResponse;
import com.campus.complaint.dto.ComplaintResponse;
import com.campus.complaint.dto.DepartmentRequest;
import com.campus.complaint.dto.DepartmentResponse;
import com.campus.complaint.dto.DashboardStats;
import com.campus.complaint.dto.StaffCreateRequest;
import com.campus.complaint.dto.StaffResponse;
import com.campus.complaint.dto.StaffUpdateRequest;
import com.campus.complaint.dto.StudentResponse;
import com.campus.complaint.dto.UpdateStatusRequest;
import com.campus.complaint.entity.ComplaintStatus;
import com.campus.complaint.entity.Priority;
import com.campus.complaint.repository.UserRepository;
import com.campus.complaint.security.SecurityUtil;
import com.campus.complaint.security.UserPrincipal;
import com.campus.complaint.service.AdminService;
import com.campus.complaint.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final ComplaintService complaintService;
    private final UserRepository userRepository;

    @GetMapping("/dashboard")
    public DashboardStats dashboard() {
        return adminService.dashboard();
    }

    @GetMapping("/complaints")
    public Page<ComplaintResponse> complaints(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ComplaintStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return adminService.listComplaints(keyword, status, priority, departmentId, page, size);
    }

    @GetMapping("/complaints/{id}")
    public ComplaintResponse complaint(@PathVariable Long id,
                                       @AuthenticationPrincipal UserPrincipal principal) {
        return complaintService.getComplaint(id,
                SecurityUtil.currentUser(principal, userRepository));
    }

    @PutMapping("/complaints/{id}/assign")
    public ComplaintResponse assign(@PathVariable Long id,
                                    @RequestBody AssignRequest request,
                                    @AuthenticationPrincipal UserPrincipal principal) {
        return complaintService.assign(id, request.staffId(), request.departmentId(),
                SecurityUtil.currentUser(principal, userRepository));
    }

    @PutMapping("/complaints/{id}/status")
    public ComplaintResponse updateStatus(@PathVariable Long id,
                                          @Valid @RequestBody UpdateStatusRequest request,
                                          @AuthenticationPrincipal UserPrincipal principal) {
        return complaintService.updateStatus(id,
                SecurityUtil.currentUser(principal, userRepository),
                request.toStatus(), request.comment());
    }

    @GetMapping("/students")
    public List<StudentResponse> students() {
        return adminService.listStudents();
    }

    @PutMapping("/students/{userId}/toggle-active")
    public ApiResponse toggleStudentActive(@PathVariable Long userId) {
        return adminService.toggleStudentActive(userId);
    }

    @GetMapping("/staff")
    public List<StaffResponse> staff() {
        return adminService.listStaff();
    }

    @PostMapping("/staff")
    public ResponseEntity<StaffResponse> createStaff(@Valid @RequestBody StaffCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createStaff(request));
    }

    @PutMapping("/staff/{id}")
    public StaffResponse updateStaff(@PathVariable Long id,
                                     @Valid @RequestBody StaffUpdateRequest request) {
        return adminService.updateStaff(id, request);
    }

    @PutMapping("/staff/{id}/toggle-active")
    public ApiResponse toggleStaffActive(@PathVariable Long id) {
        return adminService.toggleStaffActive(id);
    }

    @DeleteMapping("/staff/{id}")
    public ApiResponse deleteStaff(@PathVariable Long id) {
        return adminService.deleteStaff(id);
    }

    @GetMapping("/departments")
    public List<DepartmentResponse> departments() {
        return adminService.listDepartments();
    }

    @PostMapping("/departments")
    public ResponseEntity<DepartmentResponse> createDepartment(
            @Valid @RequestBody DepartmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.createDepartment(request));
    }

    @PutMapping("/departments/{id}")
    public DepartmentResponse updateDepartment(@PathVariable Long id,
                                               @Valid @RequestBody DepartmentRequest request) {
        return adminService.updateDepartment(id, request);
    }

    @DeleteMapping("/departments/{id}")
    public ApiResponse deleteDepartment(@PathVariable Long id) {
        return adminService.deleteDepartment(id);
    }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return adminService.listCategories();
    }

    @PostMapping("/categories")
    public ResponseEntity<CategoryResponse> createCategory(
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.createCategory(request));
    }

    @PutMapping("/categories/{id}")
    public CategoryResponse updateCategory(@PathVariable Long id,
                                           @Valid @RequestBody CategoryRequest request) {
        return adminService.updateCategory(id, request);
    }

    @DeleteMapping("/categories/{id}")
    public ApiResponse deleteCategory(@PathVariable Long id) {
        return adminService.deleteCategory(id);
    }

    @GetMapping("/analytics")
    public AnalyticsResponse analytics() {
        return adminService.analytics();
    }
}
