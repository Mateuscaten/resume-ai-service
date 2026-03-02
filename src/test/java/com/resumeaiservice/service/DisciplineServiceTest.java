package com.resumeaiservice.service;

import com.resumeaiservice.common.BadRequestException;
import com.resumeaiservice.common.ResourceNotFoundException;
import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.domain.Discipline;
import com.resumeaiservice.domain.UserRole;
import com.resumeaiservice.repository.DisciplineRepository;
import com.resumeaiservice.support.IntegrationTestBase;
import com.resumeaiservice.web.dto.DisciplineResponse;
import com.resumeaiservice.web.dto.DisciplineUpsertRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DisciplineServiceTest extends IntegrationTestBase {

    @Autowired
    private DisciplineService disciplineService;

    @Autowired
    private DisciplineRepository disciplineRepository;

    @Test
    void shouldCreateAndUpdateDiscipline() {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        authenticateAs(user);

        DisciplineResponse created = disciplineService.create(new DisciplineUpsertRequest("Matematica", "desc"));
        DisciplineResponse updated = disciplineService.update(created.id(), new DisciplineUpsertRequest("Matematica II", "desc2"));

        assertEquals("Matematica II", updated.name());
        assertEquals(user.getId(), updated.userId());
        assertTrue(updated.active());
    }

    @Test
    void shouldListByActiveFilter() {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        authenticateAs(user);

        disciplineService.create(new DisciplineUpsertRequest("Ativa", "desc"));
        Discipline inactive = createDisciplineEntity(user, "Inativa");
        inactive.setActive(false);
        disciplineRepository.save(inactive);

        assertEquals(1, disciplineService.findAll(true).size());
        assertEquals(1, disciplineService.findAll(false).size());
        assertEquals(2, disciplineService.findAll(null).size());
    }

    @Test
    void shouldDeleteWhenNoLinkedLessons() {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        authenticateAs(user);

        DisciplineResponse created = disciplineService.create(new DisciplineUpsertRequest("Historia", "desc"));
        disciplineService.delete(created.id());

        assertThrows(ResourceNotFoundException.class, () -> disciplineService.findById(created.id()));
    }

    @Test
    void shouldBlockDeleteWhenDisciplineHasLessons() {
        AppUser user = createUser("mateus", "123", UserRole.ADMIN);
        Discipline discipline = createDisciplineEntity(user, "Biologia");
        createLessonEntity(user, discipline, "Aula");
        authenticateAs(user);

        assertThrows(BadRequestException.class, () -> disciplineService.delete(discipline.getId()));
    }
}
