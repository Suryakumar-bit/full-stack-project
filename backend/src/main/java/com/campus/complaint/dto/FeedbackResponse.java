package com.campus.complaint.dto;

import java.time.LocalDateTime;

public record FeedbackResponse(Long id, Integer rating, String comment, LocalDateTime createdAt) {
}
