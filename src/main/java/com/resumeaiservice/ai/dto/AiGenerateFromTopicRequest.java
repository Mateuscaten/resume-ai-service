package com.resumeaiservice.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.UUID;

public record AiGenerateFromTopicRequest(
        @NotNull UUID lessonId,
        String title,
        @NotBlank String topic,
        Set<String> tags,
        Boolean saveAsLessonSummary
) {
}
