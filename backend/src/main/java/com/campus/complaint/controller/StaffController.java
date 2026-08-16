package com.campus.complaint.controller;

import com.campus.complaint.dto.ApiResponse;
import com.campus.complaint.dto.ComplaintResponse;
import com.campus.complaint.dto.DashboardStats;
import com.campus.complaint.dto.NotificationResponse;
import com.campus.complaint.dto.UpdateStatusRequest;
import com.campus.complaint.dto.UserResponse;
import com.campus.complaint.entity.ComplaintStatus;
import com.campus.complaint.entity.Priority;
import com.campus.complaint.entity.Staff;
import com.campus.complaint.repository.StaffRepository;
import com.campus.complaint.repository.UserRepository;
import com.campus.complaint.security.SecurityUtil;
import com.campus.complaint.security.UserPrincipal;
import com.campus.complaint.service.ComplaintService;
import com.campus.complaint.service.NotificationService;
import com.campus.complaint.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/staff")
@PreAuthorize("hasRole('STAFF')")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;
    private final ComplaintService complaintService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final StaffRepository staffRepository;

    @GetMapping("/dashboard")
    public DashboardStats dashboard(@AuthenticationPrincipal UserPrincipal principal) {
        return complaintService.staffDashboard(principal.getId());
    }

    @GetMapping("/profile")
    public UserResponse profile(@AuthenticationPrincipal UserPrincipal principal) {
        var user = SecurityUtil.currentUser(principal, userRepository);
        Staff staff = staffRepository.findByUserId(user.getId()).orElse(null);
        return UserResponse.fromStaff(user, staff != null ? staff.getDesignation() : null);
    }

    @GetMapping("/complaints")
    public Page<ComplaintResponse> complaints(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) ComplaintStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return staffService.assignedComplaints(principal.getId(), status, priority, page, size);
    }

    @PutMapping("/complaints/{id}/status")
    public ComplaintResponse updateStatus(@AuthenticationPrincipal UserPrincipal principal,
                                          @PathVariable Long id,
                                          @Valid @RequestBody UpdateStatusRequest request) {
        return complaintService.updateStatus(id,
                SecurityUtil.currentUser(principal, userRepository),
                request.toStatus(), request.comment());
    }

    @GetMapping("/notifications")
    public List<NotificationResponse> notifications(@AuthenticationPrincipal UserPrincipal principal) {
        return notificationService.listForUser(principal.getId());
    }

    @GetMapping("/notifications/unread-count")
    public long unreadCount(@AuthenticationPrincipal UserPrincipal principal) {
        return notificationService.unreadCount(principal.getId());
    }

    @PutMapping("/notifications/{id}/read")
    public ApiResponse markRead(@AuthenticationPrincipal UserPrincipal principal,
                                @PathVariable Long id) {
        notificationService.markRead(principal.getId(), id);
        return ApiResponse.ok("Notification marked as read");
    }

    @PutMapping("/notifications/read-all")
    public ApiResponse markAllRead(@AuthenticationPrincipal UserPrincipal principal) {
        notificationService.markAllRead(principal.getId());
        return ApiResponse.ok("All notifications marked as read");
    }
}
