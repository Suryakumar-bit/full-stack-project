package com.campus.complaint.controller;

import com.campus.complaint.dto.ApiResponse;
import com.campus.complaint.dto.CategoryResponse;
import com.campus.complaint.dto.ComplaintRequest;
import com.campus.complaint.dto.ComplaintResponse;
import com.campus.complaint.dto.FeedbackRequest;
import com.campus.complaint.repository.UserRepository;
import com.campus.complaint.security.SecurityUtil;
import com.campus.complaint.security.UserPrincipal;
import com.campus.complaint.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;
    private final UserRepository userRepository;

    @GetMapping("/complaints/categories")
    public List<CategoryResponse> categories() {
        return complaintService.listCategories();
    }

    @PostMapping("/complaints")
    public ResponseEntity<ComplaintResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestPart("complaint") ComplaintRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        ComplaintResponse created = complaintService.create(
                SecurityUtil.currentUser(principal, userRepository), request, files);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/complaints/my")
    public Page<ComplaintResponse> myComplaints(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) com.campus.complaint.entity.ComplaintStatus status,
            @RequestParam(required = false) com.campus.complaint.entity.Priority priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return complaintService.getMyComplaints(principal.getId(), status, priority, page, size);
    }

    @GetMapping("/complaints/{id}")
    public ComplaintResponse getById(@AuthenticationPrincipal UserPrincipal principal,
                                     @PathVariable Long id) {
        return complaintService.getComplaint(id,
                SecurityUtil.currentUser(principal, userRepository));
    }

    @PostMapping("/complaints/{id}/comments")
    public ComplaintResponse addComment(@AuthenticationPrincipal UserPrincipal principal,
                                        @PathVariable Long id,
                                        @Valid @RequestBody com.campus.complaint.dto.CommentRequest request) {
        return complaintService.addComment(id,
                SecurityUtil.currentUser(principal, userRepository), request.comment());
    }

    @PostMapping("/complaints/{id}/feedback")
    public ApiResponse submitFeedback(@AuthenticationPrincipal UserPrincipal principal,
                                      @PathVariable Long id,
                                      @Valid @RequestBody FeedbackRequest request) {
        return complaintService.submitFeedback(id,
                SecurityUtil.currentUser(principal, userRepository), request);
    }
}
