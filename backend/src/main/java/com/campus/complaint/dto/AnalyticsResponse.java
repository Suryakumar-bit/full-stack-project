package com.campus.complaint.dto;

import java.util.List;
import java.util.Map;

/**
 * Admin analytics payload for charts.
 */
public record AnalyticsResponse(
        long totalComplaints,
        double averageRating,
        double resolutionRate,
        Map<String, Long> byCategory,
        Map<String, Long> byStatus,
        Map<String, Long> byDepartment,
        Map<String, Long> byPriority,
        List<MonthlyCount> byMonth
) {

    public record MonthlyCount(String month, long count) {
    }
}
