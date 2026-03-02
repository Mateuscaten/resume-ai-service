package com.resumeaiservice.ai;

import com.resumeaiservice.ai.dto.TextExtractionResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class TextExtractionServiceTest {

    @Test
    void shouldExtractTxtPreview() {
        TextExtractionService service = new TextExtractionService(12000);
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "nota.txt",
                "text/plain",
                "Resumo da aula de matematica".getBytes(StandardCharsets.UTF_8)
        );

        TextExtractionResponse response = service.extractPreview(file);

        assertEquals("nota.txt", response.fileName());
        assertEquals("Resumo da aula de matematica", response.extractedText());
        assertFalse(response.truncatedPreview());
    }
}
