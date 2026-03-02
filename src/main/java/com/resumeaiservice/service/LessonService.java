package com.resumeaiservice.service;

import com.resumeaiservice.common.BadRequestException;
import com.resumeaiservice.common.ResourceNotFoundException;
import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.domain.Discipline;
import com.resumeaiservice.domain.Lesson;
import com.resumeaiservice.repository.DisciplineRepository;
import com.resumeaiservice.repository.LessonRepository;
import com.resumeaiservice.repository.SummaryRepository;
import com.resumeaiservice.security.CurrentUserProvider;
import com.resumeaiservice.web.dto.LessonResponse;
import com.resumeaiservice.web.dto.LessonUpsertRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;
    private final DisciplineRepository disciplineRepository;
    private final SummaryRepository summaryRepository;
    private final CurrentUserProvider currentUserProvider;

    public LessonService(
            LessonRepository lessonRepository,
            DisciplineRepository disciplineRepository,
            SummaryRepository summaryRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.lessonRepository = lessonRepository;
        this.disciplineRepository = disciplineRepository;
        this.summaryRepository = summaryRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public LessonResponse create(LessonUpsertRequest request) {
        AppUser user = currentUserProvider.getCurrentUser();
        Discipline discipline = getDiscipline(request.disciplineId(), user.getId());
        Lesson lesson = new Lesson();
        lesson.setUser(user);
        apply(lesson, request, discipline);
        lesson = lessonRepository.save(lesson);
        return toResponse(lesson);
    }

    @Transactional(readOnly = true)
    public Page<LessonResponse> findAll(
            UUID disciplineId,
            Boolean hasSummary,
            int page,
            int size,
            String sortBy,
            Sort.Direction direction
    ) {
        AppUser user = currentUserProvider.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<Lesson> items = lessonRepository.search(user.getId(), disciplineId, hasSummary, pageable);
        return items.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public LessonResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public LessonResponse update(UUID id, LessonUpsertRequest request) {
        AppUser user = currentUserProvider.getCurrentUser();
        Lesson lesson = getEntity(id);
        Discipline discipline = getDiscipline(request.disciplineId(), user.getId());
        apply(lesson, request, discipline);
        lesson = lessonRepository.save(lesson);
        return toResponse(lesson);
    }

    @Transactional
    public void delete(UUID id) {
        Lesson lesson = getEntity(id);
        if (summaryRepository.existsByLessonIdAndUserId(lesson.getId(), lesson.getUser().getId())) {
            throw new BadRequestException("Não é possível excluir aula com resumo vinculado.");
        }
        lessonRepository.delete(lesson);
    }

    private Lesson getEntity(UUID id) {
        AppUser user = currentUserProvider.getCurrentUser();

        return lessonRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Aula não encontrada: " + id));
    }

    private Discipline getDiscipline(UUID disciplineId, UUID userId) {
        return disciplineRepository.findByIdAndUserId(disciplineId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Disciplina não encontrada: " + disciplineId));
    }

    private void apply(Lesson lesson, LessonUpsertRequest request, Discipline discipline) {
        lesson.setDiscipline(discipline);
        lesson.setTitle(request.title().trim());
        lesson.setDescription(request.description());
        lesson.setLessonDate(request.lessonDate());
    }

    private LessonResponse toResponse(Lesson lesson) {
        return new LessonResponse(
                lesson.getId(),
                lesson.getUser().getId(),
                lesson.getDiscipline().getId(),
                lesson.getDiscipline().getName(),
                lesson.getTitle(),
                lesson.getDescription(),
                lesson.getLessonDate(),
                lesson.getCreatedAt(),
                lesson.getUpdatedAt()
        );
    }
}
