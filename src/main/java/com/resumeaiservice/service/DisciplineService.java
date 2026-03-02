package com.resumeaiservice.service;

import com.resumeaiservice.common.BadRequestException;
import com.resumeaiservice.common.ResourceNotFoundException;
import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.domain.Discipline;
import com.resumeaiservice.repository.DisciplineRepository;
import com.resumeaiservice.repository.LessonRepository;
import com.resumeaiservice.security.CurrentUserProvider;
import com.resumeaiservice.web.dto.DisciplineResponse;
import com.resumeaiservice.web.dto.DisciplineUpsertRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class DisciplineService {

    private final DisciplineRepository disciplineRepository;
    private final LessonRepository lessonRepository;
    private final CurrentUserProvider currentUserProvider;

    public DisciplineService(
            DisciplineRepository disciplineRepository,
            LessonRepository lessonRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.disciplineRepository = disciplineRepository;
        this.lessonRepository = lessonRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public DisciplineResponse create(DisciplineUpsertRequest request) {
        AppUser user = currentUserProvider.getCurrentUser();
        Discipline discipline = new Discipline();
        discipline.setUser(user);
        apply(discipline, request);
        discipline = disciplineRepository.save(discipline);
        return toResponse(discipline);
    }

    @Transactional(readOnly = true)
    public List<DisciplineResponse> findAll(Boolean active) {
        AppUser user = currentUserProvider.getCurrentUser();

        List<Discipline> items = active == null
                ? disciplineRepository.findAllByUserId(user.getId())
                : disciplineRepository.findAllByUserIdAndActive(user.getId(), active);

        return items.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DisciplineResponse findById(UUID id) {
        Discipline discipline = getEntity(id);
        return toResponse(discipline);
    }

    @Transactional
    public DisciplineResponse update(UUID id, DisciplineUpsertRequest request) {
        Discipline discipline = getEntity(id);
        apply(discipline, request);
        discipline = disciplineRepository.save(discipline);
        return toResponse(discipline);
    }

    @Transactional
    public void delete(UUID id) {
        Discipline discipline = getEntity(id);
        if (lessonRepository.existsByUserIdAndDisciplineId(discipline.getUser().getId(), discipline.getId())) {
            throw new BadRequestException("Não é possível excluir disciplina com aulas vinculadas.");
        }
        disciplineRepository.delete(discipline);
    }

    private Discipline getEntity(UUID id) {
        AppUser user = currentUserProvider.getCurrentUser();

        return disciplineRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Disciplina não encontrada: " + id));
    }

    private void apply(Discipline discipline, DisciplineUpsertRequest request) {
        discipline.setName(request.name().trim());
        discipline.setDescription(request.description());
    }

    private DisciplineResponse toResponse(Discipline discipline) {
        return new DisciplineResponse(
                discipline.getId(),
                discipline.getUser().getId(),
                discipline.getName(),
                discipline.getDescription(),
                discipline.isActive(),
                discipline.getCreatedAt(),
                discipline.getUpdatedAt()
        );
    }
}
