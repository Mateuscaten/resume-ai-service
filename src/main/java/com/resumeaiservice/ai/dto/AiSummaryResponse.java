package com.resumeaiservice.ai.dto;

import com.resumeaiservice.web.dto.SummaryResponse;

import java.util.Set;

public record AiSummaryResponse(
        String generatedText,
        Set<String> generatedTags,
        int promptTokens,
        int replyTokens,
        boolean saved,
        SummaryResponse savedSummary
) {
}
