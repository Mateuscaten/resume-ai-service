package com.resumeaiservice.repository;

import com.resumeaiservice.domain.Summary;
import com.resumeaiservice.domain.SummaryOrigin;
import com.resumeaiservice.repository.custom.SummarySearchRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SummaryRepository extends JpaRepository<Summary, UUID>, SummarySearchRepository {

    @Query("""
            select distinct s from Summary s
            left join fetch s.lesson l
            left join fetch l.discipline
            left join fetch s.tags
            where s.id = :id and s.user.id = :userId
            """)
    Optional<Summary> findWithAssociationsByIdAndUserId(UUID id, UUID userId);

    @EntityGraph(attributePaths = {"lesson", "lesson.discipline", "tags"})
    Optional<Summary> findByLessonIdAndUserId(UUID lessonId, UUID userId);

    Optional<Summary> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByLessonIdAndUserId(UUID lessonId, UUID userId);

    long countByUserId(UUID userId);

    long countByUserIdAndOriginIn(UUID userId, Collection<SummaryOrigin> origins);

    @EntityGraph(attributePaths = {"lesson", "lesson.discipline"})
    List<Summary> findByUserIdAndCreatedAtAfterOrderByCreatedAtDesc(UUID userId, OffsetDateTime createdAt);
}
