package com.resumeaiservice.ai;

import com.resumeaiservice.ai.dto.AiGenerateFromTextRequest;
import com.resumeaiservice.ai.dto.AiGenerateFromTopicRequest;
import com.resumeaiservice.ai.dto.AiSummaryResponse;
import com.resumeaiservice.ai.dto.ContentGeneratorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeaiservice.domain.SummaryOrigin;
import com.resumeaiservice.service.SummaryService;
import com.resumeaiservice.web.dto.SummaryResponse;
import com.resumeaiservice.web.dto.SummaryUpsertRequest;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiServiceTest {

    @Test
    void shouldGenerateFromTextWithoutSaving() {
        AiService aiService = new AiService(new FakeClient(), new AiPromptBuilder(), new FakeSummaryService(), new ObjectMapper());

        AiSummaryResponse response = aiService.generateFromText(new AiGenerateFromTextRequest(
                UUID.randomUUID(),
                "Titulo",
                "Texto base",
                Set.of("ia"),
                false
        ));

        assertFalse(response.saved());
        assertTrue(response.generatedText().contains("Resumo de teste"));
        assertTrue(response.generatedText().contains("Introdução"));
        assertTrue(response.generatedText().contains("Seção 1 - Conceito central"));
        assertTrue(response.generatedTags().contains("biologia"));
        assertTrue(response.generatedTags().contains("ia"));
    }

    @Test
    void shouldGenerateFromTopicAndSave() {
        AiService aiService = new AiService(new FakeClient(), new AiPromptBuilder(), new FakeSummaryService(), new ObjectMapper());

        AiSummaryResponse response = aiService.generateFromTopic(new AiGenerateFromTopicRequest(
                UUID.randomUUID(),
                null,
                "fotossintese",
                Set.of("bio"),
                true
        ));

        assertTrue(response.saved());
        assertEquals(SummaryOrigin.TOPIC, response.savedSummary().origin());
        assertTrue(response.generatedTags().contains("bio"));
    }

    private static class FakeClient extends ContentGeneratorClient {
        FakeClient() {
            super(null, new ObjectMapper(), "", "", "", "", "", "", "", 0, 0.0, 0);
        }

        @Override
        public ContentGeneratorResponse generateSummary(String prompt) {
            return new ContentGeneratorResponse("""
                    {
                      "title": "Resumo de teste",
                      "introduction": "Introducao de teste",
                      "sections": [
                        {
                          "title": "Conceito central",
                          "content": "Explicacao do conceito",
                          "examples": ["Exemplo 1", "Exemplo 2"]
                        }
                      ],
                      "conclusion": "Conclusao objetiva",
                      "tags": ["biologia", "celula"]
                    }
                    """, 10, 20);
        }
    }

    private static class FakeSummaryService extends SummaryService {
        FakeSummaryService() {
            super(null, null, null, null);
        }

        @Override
        public SummaryResponse create(SummaryUpsertRequest request) {
            return new SummaryResponse(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    request.lessonId(),
                    "Aula",
                    UUID.randomUUID(),
                    "Disciplina",
                    request.title(),
                    request.content(),
                    request.origin(),
                    request.content().length(),
                    request.tags(),
                    OffsetDateTime.now(),
                    OffsetDateTime.now()
            );
        }
    }
}
