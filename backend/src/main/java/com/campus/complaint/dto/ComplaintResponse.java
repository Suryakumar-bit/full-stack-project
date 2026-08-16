package com.campus.complaint.dto;

import com.campus.complaint.entity.Complaint;
import com.campus.complaint.entity.ComplaintComment;
import com.campus.complaint.entity.ComplaintImage;
import com.campus.complaint.entity.ComplaintStatus;
import com.campus.complaint.entity.ComplaintStatusHistory;
import com.campus.complaint.entity.Priority;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Full complaint detail used on detail pages and dashboards.
 */
public record ComplaintResponse(
        Long id,
        String complaintNo,
        String title,
        String description,
        String location,
        Priority priority,
        ComplaintStatus status,
        String studentName,
        String category,
        String department,
        String assignedStaff,
        String resolutionNotes,
        LocalDateTime resolvedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<Image> images,
        List<Comment> comments,
        List<StatusHistory> statusHistory,
        FeedbackResponse feedback
) {

    public record Image(Long id, String fileName, String url) {
    }

    public record Comment(Long id, String comment, boolean resolution, String authorName, LocalDateTime createdAt) {
    }

    public record StatusHistory(Long id, String fromStatus, String toStatus, String changedBy, String comment, LocalDateTime changedAt) {
    }

    public static ComplaintResponse from(Complaint c, String urlPrefix) {
        List<Image> images = (c.getImages() == null ? List.<ComplaintImage>of() : c.getImages()).stream()
                .map(i -> new Image(i.getId(), i.getFileName(),
                        urlPrefix + i.getFilePath()))
                .toList();

        List<Comment> comments = (c.getComments() == null ? List.<ComplaintComment>of() : c.getComments()).stream()
                .map(ComplaintResponse::toComment)
                .toList();

        List<StatusHistory> history = (c.getStatusHistory() == null ? List.<ComplaintStatusHistory>of() : c.getStatusHistory()).stream()
                .map(ComplaintResponse::toHistory)
                .toList();

        FeedbackResponse feedback = c.getFeedback() == null
                ? null
                : new FeedbackResponse(c.getFeedback().getId(),
                c.getFeedback().getRating(),
                c.getFeedback().getComment(),
                c.getFeedback().getCreatedAt());

        return new ComplaintResponse(
                c.getId(),
                c.getComplaintNo(),
                c.getTitle(),
                c.getDescription(),
                c.getLocation(),
                c.getPriority(),
                c.getStatus(),
                c.getStudent().getUser().getName(),
                c.getCategory() != null ? c.getCategory().getName() : null,
                c.getDepartment() != null ? c.getDepartment().getName() : null,
                c.getAssignedStaff() != null ? c.getAssignedStaff().getUser().getName() : null,
                c.getResolutionNotes(),
                c.getResolvedAt(),
                c.getCreatedAt(),
                c.getUpdatedAt(),
                images,
                comments,
                history,
                feedback);
    }

    private static Comment toComment(ComplaintComment cc) {
        return new Comment(cc.getId(), cc.getComment(), cc.isResolution(),
                cc.getAuthor().getName(), cc.getCreatedAt());
    }

    private static StatusHistory toHistory(ComplaintStatusHistory h) {
        return new StatusHistory(h.getId(),
                h.getFromStatus() != null ? h.getFromStatus().name() : null,
                h.getToStatus().name(),
                h.getChangedBy().getName(),
                h.getComment(),
                h.getChangedAt());
    }
}
