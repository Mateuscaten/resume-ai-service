package com.resumeaiservice.web.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record LessonResponse(
        UUID id,
        UUID userId,
        UUID disciplineId,
        String disciplineName,
        String title,
        String description,
        LocalDate lessonDate,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
