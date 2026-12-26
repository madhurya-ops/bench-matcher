package com.bench.matcher.controller;

import com.bench.matcher.dto.Dtos.MatchDto;
import com.bench.matcher.dto.Dtos.ProjectDto;
import com.bench.matcher.dto.Dtos.ProjectRequest;
import com.bench.matcher.dto.Dtos.SelectionDto;
import com.bench.matcher.dto.Dtos.SelectionRequest;
import com.bench.matcher.service.ProjectService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService service;

    public ProjectController(ProjectService service) {
        this.service = service;
    }

    // ---- Both roles ----
    @GetMapping
    public List<ProjectDto> list() {
        return service.list();
    }

    @GetMapping("/{id}/matches")
    public List<MatchDto> matches(@PathVariable("id") Long id) {
        return service.matches(id);
    }

    // ---- PM only ----
    @PostMapping
    @PreAuthorize("hasRole('PM')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectDto create(@Valid @RequestBody ProjectRequest request, Principal principal) {
        return service.create(request, principal.getName());
    }

    @PostMapping("/{id}/selections")
    @PreAuthorize("hasRole('PM')")
    @ResponseStatus(HttpStatus.CREATED)
    public List<SelectionDto> select(@PathVariable("id") Long id,
                                     @Valid @RequestBody SelectionRequest request, Principal principal) {
        return service.select(id, request.associateIds(), principal.getName());
    }
}