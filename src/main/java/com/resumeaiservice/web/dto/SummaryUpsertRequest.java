package com.resumeaiservice.web.dto;

import com.resumeaiservice.domain.SummaryOrigin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.UUID;

public record SummaryUpsertRequest(
        @NotNull UUID lessonId,
        String title,
        @NotBlank String content,
        @NotNull SummaryOrigin origin,
        Set<String> tags
) {
}
