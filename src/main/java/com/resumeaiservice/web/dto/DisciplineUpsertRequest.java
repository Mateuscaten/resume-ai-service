package com.resumeaiservice.web.dto;

import jakarta.validation.constraints.NotBlank;

public record DisciplineUpsertRequest(
        @NotBlank String name,
        String description
) {
}
