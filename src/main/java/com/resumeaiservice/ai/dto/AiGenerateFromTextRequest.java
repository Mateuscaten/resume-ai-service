package com.resumeaiservice.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.UUID;

public record AiGenerateFromTextRequest(
        @NotNull UUID lessonId,
        String title,
        @NotBlank String text,
        Set<String> tags,
        Boolean saveAsLessonSummary
) {
}
