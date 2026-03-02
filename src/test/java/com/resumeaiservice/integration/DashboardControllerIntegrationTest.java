package com.resumeaiservice.integration;

import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.domain.Discipline;
import com.resumeaiservice.domain.Lesson;
import com.resumeaiservice.domain.Summary;
import com.resumeaiservice.domain.SummaryOrigin;
import com.resumeaiservice.domain.UserRole;
import com.resumeaiservice.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DashboardControllerIntegrationTest extends IntegrationTestBase {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldReturnDashboardOverviewWithRecentSummariesList() throws Exception {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);

        Discipline discipline = createDisciplineEntity(user, "Quimica");
        Lesson lesson1 = createLessonEntity(user, discipline, "Aula 1");
        Lesson lesson2 = createLessonEntity(user, discipline, "Aula 2");

        Summary recent = createSummary(user, lesson1, SummaryOrigin.FILE, "IA 1");
        Summary oldSummary = createSummary(user, lesson2, SummaryOrigin.MANUAL, "Manual");
        jdbcTemplate.update("update summary set created_at = ? where id = ?", OffsetDateTime.now().minusDays(8), oldSummary.getId());

        mockMvc.perform(get("/api/dashboard")
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDisciplines").value(1))
                .andExpect(jsonPath("$.totalLessons").value(2))
                .andExpect(jsonPath("$.totalAiSummaries").value(1))
                .andExpect(jsonPath("$.recentSummariesLast3Days.length()").value(1))
                .andExpect(jsonPath("$.recentSummariesLast3Days[0].id").value(recent.getId().toString()))
                .andExpect(jsonPath("$.recentSummariesLast3Days[0].title").value("IA 1"));
    }

    @Test
    void shouldRespectUserIsolationOnDashboard() throws Exception {
        AppUser owner = createUser("mateus", "123", UserRole.ADMIN);
        AppUser other = createUser("ana", "123", UserRole.USER);

        Discipline discipline = createDisciplineEntity(owner, "Historia");
        Lesson lesson = createLessonEntity(owner, discipline, "Aula");
        createSummary(owner, lesson, SummaryOrigin.TOPIC, "IA");

        mockMvc.perform(get("/api/dashboard")
                        .header(HttpHeaders.AUTHORIZATION, authHeaderValue(other)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDisciplines").value(0))
                .andExpect(jsonPath("$.totalLessons").value(0))
                .andExpect(jsonPath("$.totalAiSummaries").value(0))
                .andExpect(jsonPath("$.recentSummariesLast3Days.length()").value(0));
    }

    private Summary createSummary(AppUser user, Lesson lesson, SummaryOrigin origin, String title) {
        Summary summary = new Summary();
        summary.setUser(user);
        summary.setLesson(lesson);
        summary.setTitle(title);
        summary.setContent("conteudo " + title);
        summary.setOrigin(origin);
        return summaryRepository.save(summary);
    }
}
