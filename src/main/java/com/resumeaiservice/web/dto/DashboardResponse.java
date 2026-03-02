package com.resumeaiservice.web.dto;

import java.util.List;

public record DashboardResponse(
        long totalDisciplines,
        long totalLessons,
        long totalAiSummaries,
        List<DashboardRecentSummaryResponse> recentSummariesLast3Days
) {
}
