package com.resumeaiservice.service;

import com.resumeaiservice.common.BadRequestException;
import com.resumeaiservice.common.ResourceNotFoundException;
import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.domain.Lesson;
import com.resumeaiservice.domain.Summary;
import com.resumeaiservice.domain.Tag;
import com.resumeaiservice.repository.LessonRepository;
import com.resumeaiservice.repository.SummaryRepository;
import com.resumeaiservice.repository.TagRepository;
import com.resumeaiservice.repository.custom.SummarySort;
import com.resumeaiservice.security.CurrentUserProvider;
import com.resumeaiservice.web.dto.SummaryResponse;
import com.resumeaiservice.web.dto.SummaryUpsertRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SummaryService {

    private final SummaryRepository summaryRepository;
    private final LessonRepository lessonRepository;
    private final TagRepository tagRepository;
    private final CurrentUserProvider currentUserProvider;

    public SummaryService(
            SummaryRepository summaryRepository,
            LessonRepository lessonRepository,
            TagRepository tagRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.summaryRepository = summaryRepository;
        this.lessonRepository = lessonRepository;
        this.tagRepository = tagRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public SummaryResponse create(SummaryUpsertRequest request) {
        AppUser user = currentUserProvider.getCurrentUser();
        Lesson lesson = getLesson(request.lessonId(), user.getId());
        if (summaryRepository.existsByLessonIdAndUserId(request.lessonId(), user.getId())) {
            throw new BadRequestException("A aula informada já possui resumo.");
        }

        Summary summary = new Summary();
        summary.setUser(user);
        apply(summary, request, lesson, user.getId());
        summary = summaryRepository.save(summary);
        return toResponse(summary);
    }

    @Transactional(readOnly = true)
    public SummaryResponse findById(UUID id) {
        AppUser user = currentUserProvider.getCurrentUser();

        Summary summary = summaryRepository.findWithAssociationsByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resumo não encontrado: " + id));
        return toResponse(summary);
    }

    @Transactional(readOnly = true)
    public SummaryResponse findByLessonId(UUID lessonId) {
        AppUser user = currentUserProvider.getCurrentUser();

        Summary summary = summaryRepository.findByLessonIdAndUserId(lessonId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resumo não encontrado para a aula: " + lessonId));
        return toResponse(summary);
    }

    @Transactional
    public SummaryResponse update(UUID id, SummaryUpsertRequest request) {
        AppUser user = currentUserProvider.getCurrentUser();

        Summary summary = summaryRepository.findWithAssociationsByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resumo não encontrado: " + id));
        Lesson lesson = getLesson(request.lessonId(), user.getId());

        if (!summary.getLesson().getId().equals(request.lessonId())
                && summaryRepository.existsByLessonIdAndUserId(request.lessonId(), user.getId())) {
            throw new BadRequestException("A aula informada já possui resumo.");
        }

        apply(summary, request, lesson, user.getId());
        summary = summaryRepository.save(summary);
        return toResponse(summary);
    }

    @Transactional
    public void delete(UUID id) {
        AppUser user = currentUserProvider.getCurrentUser();

        Summary summary = summaryRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resumo não encontrado: " + id));
        summaryRepository.delete(summary);
    }

    @Transactional(readOnly = true)
    public Page<SummaryResponse> search(
            String q,
            UUID disciplineId,
            UUID lessonId,
            Set<String> tags,
            SummarySort sort,
            Sort.Direction direction,
            int page,
            int size
    ) {
        AppUser user = currentUserProvider.getCurrentUser();

        Pageable pageable = PageRequest.of(page, size);
        Set<String> normalizedTags = normalizeTags(tags);

        Page<Summary> summaries = summaryRepository.search(
                user.getId(),
                q,
                disciplineId,
                lessonId,
                normalizedTags,
                sort,
                direction,
                pageable
        );
        return summaries.map(this::toResponse);
    }

    private Lesson getLesson(UUID lessonId, UUID userId) {
        return lessonRepository.findByIdAndUserId(lessonId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Aula não encontrada: " + lessonId));
    }

    private void apply(Summary summary, SummaryUpsertRequest request, Lesson lesson, UUID userId) {
        summary.setLesson(lesson);
        summary.setTitle(request.title());
        summary.setContent(request.content().trim());
        summary.setOrigin(request.origin());
        summary.setTags(resolveTags(request.tags(), userId));
    }

    private Set<Tag> resolveTags(Set<String> tags, UUID userId) {
        Set<String> normalized = normalizeTags(tags);
        if (normalized.isEmpty()) {
            return new HashSet<>();
        }

        Set<Tag> resolved = new HashSet<>();
        for (String tagName : normalized) {
            Tag tag = tagRepository.findByUserIdAndName(userId, tagName)
                    .orElseGet(() -> {
                        Tag newTag = new Tag();
                        newTag.setUser(currentUserProvider.getCurrentUser());
                        newTag.setName(tagName);
                        return tagRepository.save(newTag);
                    });
            resolved.add(tag);
        }
        return resolved;
    }

    private Set<String> normalizeTags(Set<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return Set.of();
        }

        return tags.stream()
                .filter(StringUtils::hasText)
                .map(tag -> tag.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    private SummaryResponse toResponse(Summary summary) {
        return new SummaryResponse(
                summary.getId(),
                summary.getUser().getId(),
                summary.getLesson().getId(),
                summary.getLesson().getTitle(),
                summary.getLesson().getDiscipline().getId(),
                summary.getLesson().getDiscipline().getName(),
                summary.getTitle(),
                summary.getContent(),
                summary.getOrigin(),
                summary.getSizeChars(),
                summary.getTags().stream().map(Tag::getName).collect(Collectors.toSet()),
                summary.getCreatedAt(),
                summary.getUpdatedAt()
        );
    }
}
