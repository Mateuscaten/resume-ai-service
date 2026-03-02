package com.resumeaiservice.service;

import com.resumeaiservice.web.dto.DashboardResponse;
import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.domain.Discipline;
import com.resumeaiservice.domain.Lesson;
import com.resumeaiservice.domain.Summary;
import com.resumeaiservice.domain.SummaryOrigin;
import com.resumeaiservice.domain.UserRole;
import com.resumeaiservice.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardServiceTest extends IntegrationTestBase {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldReturnDashboardCountersAndRecentSummariesForCurrentUser() {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        authenticateAs(user);

        Discipline discipline = createDisciplineEntity(user, "Matematica");
        Lesson lesson1 = createLessonEntity(user, discipline, "Aula 1");
        Lesson lesson2 = createLessonEntity(user, discipline, "Aula 2");

        Summary recentSummary = createSummary(user, lesson1, SummaryOrigin.FILE, "Resumo IA");
        Summary oldSummary = createSummary(user, lesson2, SummaryOrigin.MANUAL, "Resumo antigo");

        jdbcTemplate.update("update summary set created_at = ? where id = ?", OffsetDateTime.now().minusDays(10), oldSummary.getId());

        DashboardResponse dashboard = dashboardService.getOverview();

        assertEquals(1, dashboard.totalDisciplines());
        assertEquals(2, dashboard.totalLessons());
        assertEquals(1, dashboard.totalAiSummaries());
        assertEquals(1, dashboard.recentSummariesLast3Days().size());
        assertEquals(recentSummary.getId(), dashboard.recentSummariesLast3Days().getFirst().id());
        assertEquals("Resumo IA", dashboard.recentSummariesLast3Days().getFirst().title());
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
