package com.resumeaiservice.web.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DisciplineResponse(
        UUID id,
        UUID userId,
        String name,
        String description,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
