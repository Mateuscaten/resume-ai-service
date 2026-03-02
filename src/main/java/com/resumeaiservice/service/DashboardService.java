package com.resumeaiservice.service;

import com.resumeaiservice.web.dto.DashboardRecentSummaryResponse;
import com.resumeaiservice.web.dto.DashboardResponse;
import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.domain.Summary;
import com.resumeaiservice.domain.SummaryOrigin;
import com.resumeaiservice.repository.DisciplineRepository;
import com.resumeaiservice.repository.LessonRepository;
import com.resumeaiservice.repository.SummaryRepository;
import com.resumeaiservice.security.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class DashboardService {

    private final DisciplineRepository disciplineRepository;
    private final LessonRepository lessonRepository;
    private final SummaryRepository summaryRepository;
    private final CurrentUserProvider currentUserProvider;

    public DashboardService(
            DisciplineRepository disciplineRepository,
            LessonRepository lessonRepository,
            SummaryRepository summaryRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.disciplineRepository = disciplineRepository;
        this.lessonRepository = lessonRepository;
        this.summaryRepository = summaryRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getOverview() {
        AppUser user = currentUserProvider.getCurrentUser();

        long totalDisciplines = disciplineRepository.countByUserId(user.getId());
        long totalLessons = lessonRepository.countByUserId(user.getId());
        long totalAiSummaries = summaryRepository.countByUserIdAndOriginIn(
                user.getId(),
                List.of(SummaryOrigin.FILE, SummaryOrigin.TOPIC)
        );

        OffsetDateTime threeDaysAgo = OffsetDateTime.now().minusDays(3);
        List<DashboardRecentSummaryResponse> recentSummaries = summaryRepository
                .findByUserIdAndCreatedAtAfterOrderByCreatedAtDesc(user.getId(), threeDaysAgo)
                .stream()
                .map(this::toRecentSummary)
                .toList();

        return new DashboardResponse(totalDisciplines, totalLessons, totalAiSummaries, recentSummaries);
    }

    private DashboardRecentSummaryResponse toRecentSummary(Summary summary) {
        return new DashboardRecentSummaryResponse(
                summary.getId(),
                summary.getTitle(),
                summary.getOrigin(),
                summary.getSizeChars(),
                summary.getLesson().getId(),
                summary.getLesson().getTitle(),
                summary.getLesson().getDiscipline().getId(),
                summary.getLesson().getDiscipline().getName(),
                summary.getCreatedAt()
        );
    }
}
