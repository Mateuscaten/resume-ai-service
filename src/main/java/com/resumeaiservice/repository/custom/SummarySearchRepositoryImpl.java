package com.resumeaiservice.repository.custom;

import com.resumeaiservice.domain.Summary;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public class SummarySearchRepositoryImpl implements SummarySearchRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Summary> search(
            UUID userId,
            String queryText,
            UUID disciplineId,
            UUID lessonId,
            Set<String> tags,
            SummarySort sort,
            Sort.Direction direction,
            Pageable pageable
    ) {
        StringBuilder where = new StringBuilder(" WHERE s.user_id = :userId ");
        List<Parameter> parameters = new ArrayList<>();
        parameters.add(new Parameter("userId", userId));

        boolean hasQuery = StringUtils.hasText(queryText);
        boolean hasTags = tags != null && !tags.isEmpty();

        if (hasQuery) {
            where.append(" AND to_tsvector('simple', coalesce(s.title, '') || ' ' || coalesce(s.content, '')) ")
                    .append(" @@ plainto_tsquery('simple', :queryText) ");
            parameters.add(new Parameter("queryText", queryText));
        }

        if (disciplineId != null) {
            where.append(" AND l.discipline_id = :disciplineId ");
            parameters.add(new Parameter("disciplineId", disciplineId));
        }

        if (lessonId != null) {
            where.append(" AND s.lesson_id = :lessonId ");
            parameters.add(new Parameter("lessonId", lessonId));
        }

        if (hasTags) {
            where.append(" AND EXISTS (")
                    .append(" SELECT 1 FROM summary_tag st ")
                    .append(" JOIN tag t ON t.id = st.tag_id ")
                    .append(" WHERE st.summary_id = s.id AND t.name IN (:tags) AND t.user_id = :userId ")
                    .append(") ");
            parameters.add(new Parameter("tags", tags));
        }

        String selectSql = "SELECT s.* " +
                "FROM summary s " +
                "JOIN lesson l ON l.id = s.lesson_id " +
                where +
                " ORDER BY " +
                sortClause(sort, direction, hasQuery);

        String countSql = "SELECT COUNT(*) " +
                "FROM summary s " +
                "JOIN lesson l ON l.id = s.lesson_id " +
                where;

        Query dataQuery = entityManager.createNativeQuery(selectSql, Summary.class);
        Query totalQuery = entityManager.createNativeQuery(countSql);

        applyParameters(parameters, dataQuery);
        applyParameters(parameters, totalQuery);

        dataQuery.setFirstResult((int) pageable.getOffset());
        dataQuery.setMaxResults(pageable.getPageSize());

        @SuppressWarnings("unchecked")
        List<Summary> content = dataQuery.getResultList();
        long total = ((Number) totalQuery.getSingleResult()).longValue();

        return new PageImpl<>(content, pageable, total);
    }

    private String sortClause(SummarySort sort, Sort.Direction direction, boolean hasQuery) {
        SummarySort safeSort = sort == null ? SummarySort.DATE : sort;
        Sort.Direction safeDirection = direction == null ? Sort.Direction.DESC : direction;

        return switch (safeSort) {
            case SIZE -> "s.size_chars " + safeDirection.name() + ", s.created_at DESC";
            case RELEVANCE -> {
                if (hasQuery) {
                    yield "ts_rank(to_tsvector('simple', coalesce(s.title, '') || ' ' || coalesce(s.content, '')), " +
                            "plainto_tsquery('simple', :queryText)) " + safeDirection.name() + ", s.created_at DESC";
                }
                yield "s.created_at DESC";
            }
            case DATE -> "s.created_at " + safeDirection.name();
        };
    }

    private void applyParameters(List<Parameter> parameters, Query query) {
        for (Parameter parameter : parameters) {
            query.setParameter(parameter.name(), parameter.value());
        }
    }

    private record Parameter(String name, Object value) {
    }
}
