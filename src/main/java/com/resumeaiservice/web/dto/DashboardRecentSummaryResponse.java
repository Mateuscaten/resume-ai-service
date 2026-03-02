package com.resumeaiservice.web.dto;

import com.resumeaiservice.domain.SummaryOrigin;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DashboardRecentSummaryResponse(
        UUID id,
        String title,
        SummaryOrigin origin,
        Integer sizeChars,
        UUID lessonId,
        String lessonTitle,
        UUID disciplineId,
        String disciplineName,
        OffsetDateTime createdAt
) {
}
