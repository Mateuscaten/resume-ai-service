package com.resumeaiservice.ai.dto;

public record TextExtractionResponse(
        String fileName,
        String extractedText,
        int totalChars,
        boolean truncatedPreview
) {
}
