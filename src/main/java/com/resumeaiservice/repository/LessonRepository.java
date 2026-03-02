package com.resumeaiservice.repository;

import com.resumeaiservice.domain.Lesson;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LessonRepository extends JpaRepository<Lesson, UUID> {
    List<Lesson> findAllByUserId(UUID userId);

    List<Lesson> findAllByUserIdAndDisciplineId(UUID userId, UUID disciplineId);

    @Query("""
            SELECT l
            FROM Lesson l
            WHERE l.user.id = :userId
              AND (:disciplineId IS NULL OR l.discipline.id = :disciplineId)
              AND (
                    :hasSummary IS NULL
                    OR (:hasSummary = TRUE AND l.summary IS NOT NULL)
                    OR (:hasSummary = FALSE AND l.summary IS NULL)
                  )
            """)
    Page<Lesson> search(
            @Param("userId") UUID userId,
            @Param("disciplineId") UUID disciplineId,
            @Param("hasSummary") Boolean hasSummary,
            Pageable pageable
    );

    Optional<Lesson> findByIdAndUserId(UUID id, UUID userId);

    long countByUserId(UUID userId);

    boolean existsByUserIdAndDisciplineId(UUID userId, UUID disciplineId);
}
