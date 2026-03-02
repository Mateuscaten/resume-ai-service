package com.resumeaiservice.web.dto;

import com.resumeaiservice.domain.SummaryOrigin;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

public record SummaryResponse(
        UUID id,
        UUID userId,
        UUID lessonId,
        String lessonTitle,
        UUID disciplineId,
        String disciplineName,
        String title,
        String content,
        SummaryOrigin origin,
        Integer sizeChars,
        Set<String> tags,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
