package com.campus.complaint.dto;

import com.campus.complaint.entity.Complaint;
import com.campus.complaint.entity.ComplaintStatus;
import com.campus.complaint.entity.Priority;

import java.util.List;
import java.util.Map;

/**
 * Dashboard statistics, one set per role.
 */
public record DashboardStats(
        long total,
        long pending,
        long inProgress,
        long resolved,
        long closed,
        Map<String, Long> byStatus,
        Map<String, Long> byPriority,
        List<ComplaintResponse> recent
) {

    public static DashboardStats of(long total, long pending, long inProgress,
                                    long resolved, long closed,
                                    Map<String, Long> byStatus,
                                    Map<String, Long> byPriority,
                                    List<ComplaintResponse> recent) {
        return new DashboardStats(total, pending, inProgress, resolved, closed,
                byStatus, byPriority, recent);
    }
}
