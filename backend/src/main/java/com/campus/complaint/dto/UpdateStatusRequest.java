package com.campus.complaint.dto;

import com.campus.complaint.entity.ComplaintStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Payload for advancing a complaint's status.
 */
public record UpdateStatusRequest(
        @NotNull(message = "Target status is required")
        ComplaintStatus toStatus,

        String comment
) {
}
