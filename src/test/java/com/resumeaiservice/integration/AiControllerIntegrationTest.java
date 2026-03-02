package com.resumeaiservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.domain.Discipline;
import com.resumeaiservice.domain.Lesson;
import com.resumeaiservice.domain.UserRole;
import com.resumeaiservice.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AiControllerIntegrationTest extends IntegrationTestBase {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldExtractTextFromTxtFile() throws Exception {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "conteudo.txt",
                "text/plain",
                "Texto de exemplo para extracao".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/ai/extract-text")
                        .file(file)
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("conteudo.txt"));
    }

    @Test
    void shouldValidateAiSummaryPayloads() throws Exception {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        Discipline discipline = createDisciplineEntity(user, "Bio");
        Lesson lesson = createLessonEntity(user, discipline, "Aula");

        mockMvc.perform(post("/api/ai/summaries/from-topic")
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "lessonId", lesson.getId(),
                                "title", "Mitose",
                                "topic", "",
                                "tags", List.of("bio"),
                                "saveAsLessonSummary", false
                        ))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/ai/summaries/from-text")
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "lessonId", lesson.getId(),
                                "title", "Mitose",
                                "text", "",
                                "tags", List.of("bio"),
                                "saveAsLessonSummary", false
                        ))))
                .andExpect(status().isBadRequest());
    }
}
