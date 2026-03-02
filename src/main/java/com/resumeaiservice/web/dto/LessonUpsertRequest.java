package com.resumeaiservice.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record LessonUpsertRequest(
        @NotNull UUID disciplineId,
        @NotBlank String title,
        String description,
        LocalDate lessonDate
) {
}
