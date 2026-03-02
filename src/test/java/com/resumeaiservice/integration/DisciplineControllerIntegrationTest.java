package com.resumeaiservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.domain.Discipline;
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

class DisciplineControllerIntegrationTest extends IntegrationTestBase {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldExecuteCrudForDiscipline() throws Exception {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        String auth = authHeaderValue(user);

        String response = mockMvc.perform(post("/api/disciplines")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Matematica"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(user.getId().toString()))
                .andReturn().getResponse().getContentAsString();

        UUID id = UUID.fromString(objectMapper.readTree(response).get("id").asText());

        mockMvc.perform(get("/api/disciplines").header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()));

        mockMvc.perform(put("/api/disciplines/{id}", id)
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Matematica II"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Matematica II"));

        mockMvc.perform(delete("/api/disciplines/{id}", id).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/disciplines")).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldNotDeleteDisciplineWhenItHasLessons() throws Exception {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        Discipline discipline = createDisciplineEntity(user, "Biologia");
        createLessonEntity(user, discipline, "Aula 01");

                mockMvc.perform(delete("/api/disciplines/{id}", discipline.getId())
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(user)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnNotFoundForDisciplineFromAnotherUser() throws Exception {
        AppUser owner = createUser("mateus", "123", UserRole.ADMIN);
        AppUser other = createUser("ana", "123", UserRole.USER);
        Discipline discipline = createDisciplineEntity(owner, "Geografia");

        mockMvc.perform(get("/api/disciplines/{id}", discipline.getId())
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(other)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldValidatePayloadWhenCreatingDiscipline() throws Exception {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);

        mockMvc.perform(post("/api/disciplines")
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", ""))))
                .andExpect(status().isBadRequest());
    }
}
