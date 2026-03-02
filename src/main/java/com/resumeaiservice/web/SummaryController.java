package com.resumeaiservice.web;

import com.resumeaiservice.repository.custom.SummarySort;
import com.resumeaiservice.service.SummaryService;
import com.resumeaiservice.web.dto.PageResponse;
import com.resumeaiservice.web.dto.SummaryResponse;
import com.resumeaiservice.web.dto.SummaryUpsertRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/summaries")
public class SummaryController {

    private final SummaryService summaryService;

    public SummaryController(SummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SummaryResponse create(@Valid @RequestBody SummaryUpsertRequest request) {
        return summaryService.create(request);
    }

    @GetMapping("/{id}")
    public SummaryResponse findById(@PathVariable UUID id) {
        return summaryService.findById(id);
    }

    @GetMapping("/by-lesson/{lessonId}")
    public SummaryResponse findByLessonId(@PathVariable UUID lessonId) {
        return summaryService.findByLessonId(lessonId);
    }

    @PutMapping("/{id}")
    public SummaryResponse update(@PathVariable UUID id, @Valid @RequestBody SummaryUpsertRequest request) {
        return summaryService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        summaryService.delete(id);
    }

    @GetMapping
    public PageResponse<SummaryResponse> search(
            @RequestParam(required = false, name = "q") String q,
            @RequestParam(required = false) UUID disciplineId,
            @RequestParam(required = false) UUID lessonId,
            @RequestParam(required = false) String tags,
            @RequestParam(defaultValue = "DATE") SummarySort sort,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return PageResponse.from(summaryService.search(
                        q,
                        disciplineId,
                        lessonId,
                        parseTags(tags),
                        sort,
                        direction,
                        page,
                        size
                )
        );
    }

    private Set<String> parseTags(String tags) {
        if (tags == null || tags.isBlank()) {
            return Set.of();
        }

        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toSet());
    }
}
