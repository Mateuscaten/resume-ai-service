package com.resumeaiservice.ai;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AiPromptBuilderTest {

    private final AiPromptBuilder aiPromptBuilder = new AiPromptBuilder();

    @Test
    void shouldBuildPromptFromTextInPortuguese() {
        String prompt = aiPromptBuilder.fromText("Texto base de teste");

        assertTrue(prompt.contains("pt-BR"));
        assertTrue(prompt.contains("Texto base de teste"));
    }

    @Test
    void shouldBuildPromptFromTopicInPortuguese() {
        String prompt = aiPromptBuilder.fromTopic("Funcoes matematicas");

        assertTrue(prompt.contains("pt-BR"));
        assertTrue(prompt.contains("Funcoes matematicas"));
    }
}
