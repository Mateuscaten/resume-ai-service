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
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SummaryControllerIntegrationTest extends IntegrationTestBase {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldExecuteCrudAndSearchForSummary() throws Exception {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        Discipline discipline = createDisciplineEntity(user, "Quimica");
        Lesson lesson = createLessonEntity(user, discipline, "Aula 01");
        String auth = authHeaderValue(user);

        String response = mockMvc.perform(post("/api/summaries")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "lessonId", lesson.getId(),
                                "title", "Resumo",
                                "content", "Conteudo principal",
                                "origin", "MANUAL",
                                "tags", List.of("quimica")
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lessonId").value(lesson.getId().toString()))
                .andReturn().getResponse().getContentAsString();

        UUID summaryId = UUID.fromString(objectMapper.readTree(response).get("id").asText());

        mockMvc.perform(get("/api/summaries/{id}", summaryId).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(summaryId.toString()));

        mockMvc.perform(get("/api/summaries/by-lesson/{lessonId}", lesson.getId())
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(summaryId.toString()));

        mockMvc.perform(put("/api/summaries/{id}", summaryId)
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "lessonId", lesson.getId(),
                                "title", "Resumo atualizado",
                                "content", "Conteudo atualizado",
                                "origin", "MANUAL",
                                "tags", List.of("quimica", "aula")
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Resumo atualizado"));

        mockMvc.perform(get("/api/summaries")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .param("lessonId", lesson.getId().toString())
                        .param("tags", "quimica")
                        .param("sort", "DATE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1));

        mockMvc.perform(delete("/api/summaries/{id}", summaryId).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldNotAllowAccessToAnotherUsersSummary() throws Exception {
        AppUser owner = createUser("mateus", "123", UserRole.ADMIN);
        AppUser other = createUser("ana", "123", UserRole.USER);

        Discipline discipline = createDisciplineEntity(owner, "Historia");
        Lesson lesson = createLessonEntity(owner, discipline, "Aula unica");

        String ownerAuth = authHeaderValue(owner);
        String response = mockMvc.perform(post("/api/summaries")
                        .header(HttpHeaders.AUTHORIZATION, ownerAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "lessonId", lesson.getId(),
                                "title", "Privado",
                                "content", "Conteudo",
                                "origin", "MANUAL",
                                "tags", List.of("privado")
                        ))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        UUID summaryId = UUID.fromString(objectMapper.readTree(response).get("id").asText());

        mockMvc.perform(get("/api/summaries/{id}", summaryId)
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(other)))
                .andExpect(status().isNotFound());
    }
}
