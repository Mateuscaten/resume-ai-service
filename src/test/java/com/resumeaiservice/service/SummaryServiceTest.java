package com.resumeaiservice.service;

import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.domain.Discipline;
import com.resumeaiservice.domain.Lesson;
import com.resumeaiservice.domain.SummaryOrigin;
import com.resumeaiservice.domain.UserRole;
import com.resumeaiservice.repository.custom.SummarySort;
import com.resumeaiservice.support.IntegrationTestBase;
import com.resumeaiservice.web.dto.SummaryResponse;
import com.resumeaiservice.web.dto.SummaryUpsertRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SummaryServiceTest extends IntegrationTestBase {

    @Autowired
    private SummaryService summaryService;

    @Test
    void shouldCreateUpdateAndSearchSummary() {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        Discipline discipline = createDisciplineEntity(user, "Quimica");
        Lesson lesson = createLessonEntity(user, discipline, "Aula 01");
        authenticateAs(user);

        SummaryResponse created = summaryService.create(new SummaryUpsertRequest(
                lesson.getId(),
                "Resumo",
                "Conteudo de teste",
                SummaryOrigin.MANUAL,
                Set.of("quimica")
        ));

        SummaryResponse updated = summaryService.update(created.id(), new SummaryUpsertRequest(
                lesson.getId(),
                "Resumo atualizado",
                "Conteudo atualizado",
                SummaryOrigin.MANUAL,
                Set.of("quimica", "aula")
        ));

        var page = summaryService.search(null, discipline.getId(), lesson.getId(), Set.of("quimica"), SummarySort.DATE, Sort.Direction.DESC, 0, 10);

        assertEquals("Resumo atualizado", updated.title());
        assertEquals(1, page.getTotalElements());
        assertEquals(user.getId(), page.getContent().getFirst().userId());
    }
}
