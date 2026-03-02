package com.resumeaiservice.ai.dto;

public record ContentGeneratorResponse(
        String text,
        int promptTokens,
        int replyTokens
) {
}
