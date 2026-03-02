package com.resumeaiservice.repository.custom;

import com.resumeaiservice.domain.Summary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;
import java.util.UUID;

public interface SummarySearchRepository {
    Page<Summary> search(
            UUID userId,
            String queryText,
            UUID disciplineId,
            UUID lessonId,
            Set<String> tags,
            SummarySort sort,
            Sort.Direction direction,
            Pageable pageable
    );
}
