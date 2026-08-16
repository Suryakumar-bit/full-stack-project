package com.campus.complaint.controller;

import com.campus.complaint.dto.ApiResponse;
import com.campus.complaint.dto.ComplaintResponse;
import com.campus.complaint.dto.DashboardStats;
import com.campus.complaint.dto.NotificationResponse;
import com.campus.complaint.dto.UserResponse;
import com.campus.complaint.entity.Student;
import com.campus.complaint.repository.StudentRepository;
import com.campus.complaint.repository.UserRepository;
import com.campus.complaint.security.SecurityUtil;
import com.campus.complaint.security.UserPrincipal;
import com.campus.complaint.service.ComplaintService;
import com.campus.complaint.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
public class StudentController {

    private final ComplaintService complaintService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;

    @GetMapping("/dashboard")
    public DashboardStats dashboard(@AuthenticationPrincipal UserPrincipal principal) {
        return complaintService.studentDashboard(principal.getId());
    }

    @GetMapping("/profile")
    public UserResponse profile(@AuthenticationPrincipal UserPrincipal principal) {
        var user = SecurityUtil.currentUser(principal, userRepository);
        Student student = studentRepository.findByUserId(user.getId()).orElse(null);
        return UserResponse.fromStudent(user,
                student != null ? student.getStudentId() : null,
                student != null ? student.getDepartment() : null,
                student != null ? student.getYear() : null);
    }

    @GetMapping("/notifications")
    public List<NotificationResponse> notifications(
            @AuthenticationPrincipal UserPrincipal principal) {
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
