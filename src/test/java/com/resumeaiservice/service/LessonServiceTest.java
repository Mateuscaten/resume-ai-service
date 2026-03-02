package com.resumeaiservice.service;

import com.resumeaiservice.common.BadRequestException;
import com.resumeaiservice.common.ResourceNotFoundException;
import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.domain.Discipline;
import com.resumeaiservice.domain.Lesson;
import com.resumeaiservice.domain.UserRole;
import com.resumeaiservice.support.IntegrationTestBase;
import org.springframework.data.domain.Sort;
import com.resumeaiservice.web.dto.LessonResponse;
import com.resumeaiservice.web.dto.LessonUpsertRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LessonServiceTest extends IntegrationTestBase {

    @Autowired
    private LessonService lessonService;

    @Test
    void shouldCreateAndUpdateLesson() {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        Discipline discipline = createDisciplineEntity(user, "Fisica");
        authenticateAs(user);

        LessonResponse created = lessonService.create(new LessonUpsertRequest(discipline.getId(), "Aula 01", "desc", null));
        LessonResponse updated = lessonService.update(created.id(), new LessonUpsertRequest(discipline.getId(), "Aula 01 Atualizada", "desc2", null));

        assertEquals("Aula 01 Atualizada", updated.title());
        assertEquals(user.getId(), updated.userId());
    }

    @Test
    void shouldListLessonsByDiscipline() {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        Discipline d1 = createDisciplineEntity(user, "Fisica");
        Discipline d2 = createDisciplineEntity(user, "Quimica");
        Lesson lessonWithSummary = createLessonEntity(user, d1, "Aula F0");
        createSummaryEntity(user, lessonWithSummary, "Resumo", "Conteudo");
        authenticateAs(user);

        lessonService.create(new LessonUpsertRequest(d1.getId(), "Aula F1", "desc", null));
        lessonService.create(new LessonUpsertRequest(d2.getId(), "Aula Q1", "desc", null));

        assertEquals(3, lessonService.findAll(null, null, 0, 20, "createdAt", Sort.Direction.DESC).getTotalElements());
        assertEquals(2, lessonService.findAll(d1.getId(), null, 0, 20, "createdAt", Sort.Direction.DESC).getTotalElements());
        assertEquals(1, lessonService.findAll(null, true, 0, 20, "createdAt", Sort.Direction.DESC).getTotalElements());
        assertEquals(2, lessonService.findAll(null, false, 0, 20, "createdAt", Sort.Direction.DESC).getTotalElements());

        var page0 = lessonService.findAll(null, null, 0, 2, "createdAt", Sort.Direction.DESC);
        var page1 = lessonService.findAll(null, null, 1, 2, "createdAt", Sort.Direction.DESC);
        assertEquals(2, page0.getContent().size());
        assertEquals(1, page1.getContent().size());
    }

    @Test
    void shouldDeleteLessonWhenNoSummaryExists() {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        Discipline discipline = createDisciplineEntity(user, "Fisica");
        authenticateAs(user);

        LessonResponse created = lessonService.create(new LessonUpsertRequest(discipline.getId(), "Aula 01", "desc", null));
        lessonService.delete(created.id());

        assertThrows(ResourceNotFoundException.class, () -> lessonService.findById(created.id()));
    }

    @Test
    void shouldBlockDeleteWhenLessonHasSummary() {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        Discipline discipline = createDisciplineEntity(user, "Fisica");
        Lesson lesson = createLessonEntity(user, discipline, "Aula");
        createSummaryEntity(user, lesson, "Resumo", "Conteudo");
        authenticateAs(user);

        assertThrows(BadRequestException.class, () -> lessonService.delete(lesson.getId()));
    }
}
