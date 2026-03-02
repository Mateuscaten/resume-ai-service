package com.resumeaiservice.repository;

import com.resumeaiservice.domain.Discipline;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DisciplineRepository extends JpaRepository<Discipline, UUID> {
    List<Discipline> findAllByUserId(UUID userId);

    List<Discipline> findAllByUserIdAndActive(UUID userId, boolean active);

    Optional<Discipline> findByIdAndUserId(UUID id, UUID userId);

    long countByUserId(UUID userId);
}
