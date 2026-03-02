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

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LessonControllerIntegrationTest extends IntegrationTestBase {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldExecuteCrudForLesson() throws Exception {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        Discipline discipline = createDisciplineEntity(user, "Fisica");
        String auth = authHeaderValue(user);

        String response = mockMvc.perform(post("/api/lessons")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "disciplineId", discipline.getId(),
                                "title", "Aula 01",
                                "description", "Intro"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.disciplineId").value(discipline.getId().toString()))
                .andReturn().getResponse().getContentAsString();

        UUID id = UUID.fromString(objectMapper.readTree(response).get("id").asText());

        mockMvc.perform(get("/api/lessons/{id}", id).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));

        mockMvc.perform(put("/api/lessons/{id}", id)
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "disciplineId", discipline.getId(),
                                "title", "Aula 01 Atualizada",
                                "description", "Atualizada"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Aula 01 Atualizada"));

        mockMvc.perform(delete("/api/lessons/{id}", id).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldNotDeleteLessonWhenItHasSummary() throws Exception {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        Discipline discipline = createDisciplineEntity(user, "Fisica");
        Lesson lesson = createLessonEntity(user, discipline, "Aula 01");
        createSummaryEntity(user, lesson, "Resumo", "Conteudo");

                mockMvc.perform(delete("/api/lessons/{id}", lesson.getId())
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(user)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldPaginateAndFilterLessonsBySummaryStatus() throws Exception {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        Discipline discipline = createDisciplineEntity(user, "Fisica");
        Lesson l1 = createLessonEntity(user, discipline, "Aula 01");
        Lesson l2 = createLessonEntity(user, discipline, "Aula 02");
        createSummaryEntity(user, l1, "Resumo", "Conteudo");

        mockMvc.perform(get("/api/lessons")
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(user))
                        .param("hasSummary", "true")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(l1.getId().toString()));

        mockMvc.perform(get("/api/lessons")
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(user))
                        .param("hasSummary", "false")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(l2.getId().toString()));

        mockMvc.perform(get("/api/lessons")
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(user))
                        .param("disciplineId", discipline.getId().toString())
                        .param("page", "0")
                        .param("size", "1")
                        .param("sortBy", "title")
                        .param("direction", "ASC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Aula 01"));
    }

    @Test
    void shouldReturnUnauthorizedWhenNoTokenProvided() throws Exception {
        mockMvc.perform(get("/api/lessons")).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnNotFoundForLessonFromAnotherUser() throws Exception {
        AppUser owner = createUser("mateus", "123", UserRole.ADMIN);
        AppUser other = createUser("ana", "123", UserRole.USER);
        Discipline discipline = createDisciplineEntity(owner, "Fisica");
        Lesson lesson = createLessonEntity(owner, discipline, "Aula");

        mockMvc.perform(get("/api/lessons/{id}", lesson.getId())
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(other)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldValidatePayloadWhenCreatingLesson() throws Exception {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);

        mockMvc.perform(post("/api/lessons")
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("title", ""))))
                .andExpect(status().isBadRequest());
    }
}
