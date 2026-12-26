package com.bench.matcher.controller;

import com.bench.matcher.dto.Dtos.AssociateDto;
import com.bench.matcher.dto.Dtos.AssociateRequest;
import com.bench.matcher.dto.Dtos.BenchSummary;
import com.bench.matcher.dto.Dtos.SelectionDto;
import com.bench.matcher.model.AssociateStatus;
import com.bench.matcher.service.AssociateService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AssociateController {
    private final AssociateService service;

    public AssociateController(AssociateService service) {
        this.service = service;
    }

    // ---- Both roles ----
    @GetMapping("/skills")
    public List<String> skills() {
        return service.skillNames();
    }

    @GetMapping("/associates")
    public List<AssociateDto> list(@RequestParam(name = "status", defaultValue = "ON_BENCH") AssociateStatus status) {
        return service.list(status);
    }

    @GetMapping("/associates/summary")
    public BenchSummary summary() {
        return service.summary();
    }

    // ---- RMG only ----
    @PostMapping("/associates")
    @PreAuthorize("hasRole('RMG')")
    @ResponseStatus(HttpStatus.CREATED)
    public AssociateDto create(@Valid @RequestBody AssociateRequest request) {
        return service.create(request);
    }

    @PutMapping("/associates/{id}")
    @PreAuthorize("hasRole('RMG')")
    public AssociateDto update(@PathVariable("id") Long id, @Valid @RequestBody AssociateRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/associates/{id}/release")
    @PreAuthorize("hasRole('RMG')")
    public AssociateDto release(@PathVariable("id") Long id) {
        return service.release(id);
    }

    @GetMapping("/selections")
    @PreAuthorize("hasRole('RMG')")
    public List<SelectionDto> pendingSelections() {
        return service.pendingSelections();
    }
}