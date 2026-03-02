package com.resumeaiservice.web;

import com.resumeaiservice.service.DisciplineService;
import com.resumeaiservice.web.dto.DisciplineResponse;
import com.resumeaiservice.web.dto.DisciplineUpsertRequest;
import jakarta.validation.Valid;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/disciplines")
public class DisciplineController {

    private final DisciplineService disciplineService;

    public DisciplineController(DisciplineService disciplineService) {
        this.disciplineService = disciplineService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DisciplineResponse create(@Valid @RequestBody DisciplineUpsertRequest request) {
        return disciplineService.create(request);
    }

    @GetMapping
    public List<DisciplineResponse> findAll(@RequestParam(required = false) Boolean active) {
        return disciplineService.findAll(active);
    }

    @GetMapping("/{id}")
    public DisciplineResponse findById(@PathVariable UUID id) {
        return disciplineService.findById(id);
    }

    @PutMapping("/{id}")
    public DisciplineResponse update(@PathVariable UUID id, @Valid @RequestBody DisciplineUpsertRequest request) {
        return disciplineService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        disciplineService.delete(id);
    }
}
