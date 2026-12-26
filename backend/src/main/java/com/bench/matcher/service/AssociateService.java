package com.bench.matcher.service;

import com.bench.matcher.dto.Dtos.AssociateDto;
import com.bench.matcher.dto.Dtos.AssociateRequest;
import com.bench.matcher.dto.Dtos.BenchSummary;
import com.bench.matcher.dto.Dtos.SelectionDto;
import com.bench.matcher.model.Associate;
import com.bench.matcher.model.AssociateStatus;
import com.bench.matcher.model.Skill;
import com.bench.matcher.repo.AssociateRepository;
import com.bench.matcher.repo.SelectionRepository;
import com.bench.matcher.repo.SkillRepository;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class AssociateService {
    private final AssociateRepository associates;
    private final SkillRepository skills;
    private final SelectionRepository selections;

    public AssociateService(AssociateRepository associates, SkillRepository skills,
                            SelectionRepository selections) {
        this.associates = associates;
        this.skills = skills;
        this.selections = selections;
    }

    @Transactional(readOnly = true)
    public List<String> skillNames() {
        return skills.findAll().stream().map(Skill::getName).sorted().toList();
    }

    @Transactional(readOnly = true)
    public List<AssociateDto> list(AssociateStatus status) {
        return associates.findByStatusOrderByFullName(status).stream().map(AssociateDto::from).toList();
    }

    /** People on the bench with this skill, free by this date, with enough experience. */
    @Transactional(readOnly = true)
    public List<AssociateDto> search(String skill, LocalDate freeBy, int minYears) {
        return list(AssociateStatus.ON_BENCH).stream()
                .filter(a -> skill == null || skill.isBlank()
                        || a.skills().stream().anyMatch(s -> s.equalsIgnoreCase(skill.trim())))
                .filter(a -> freeBy == null || !a.availableFrom().isAfter(freeBy))
                .filter(a -> a.experienceYears() >= minYears)
                .toList();
    }

    @Transactional(readOnly = true)
    public BenchSummary summary() {
        return new BenchSummary(associates.countByStatus(AssociateStatus.ON_BENCH),
                associates.countByStatus(AssociateStatus.SELECTED),
                associates.countByStatus(AssociateStatus.ALLOCATED));
    }

    public AssociateDto create(AssociateRequest request) {
        if (associates.existsByEmployeeId(request.employeeId().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This employee ID already exists");
        }
        return save(new Associate(), request);
    }

    public AssociateDto update(Long id, AssociateRequest request) {
        Associate associate = find(id);
        String newId = request.employeeId().trim();
        if (!associate.getEmployeeId().equals(newId) && associates.existsByEmployeeId(newId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This employee ID already exists");
        }
        return save(associate, request);
    }

    /** RMG removes a selected associate from the bench. The row is kept as history. */
    public AssociateDto release(Long id) {
        Associate associate = find(id);
        if (associate.getStatus() != AssociateStatus.SELECTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only an associate selected by a project manager can be removed from the bench");
        }
        associate.setStatus(AssociateStatus.ALLOCATED);
        return AssociateDto.from(associate);
    }

    /** Selections that managers have posted and RMG has not processed yet. */
    @Transactional(readOnly = true)
    public List<SelectionDto> pendingSelections() {
        return selections.findByAssociateStatusOrderBySelectedAt(AssociateStatus.SELECTED)
                .stream().map(SelectionDto::from).toList();
    }

    /** Turns skill names into Skill rows and rejects names we do not know. */
    public Set<Skill> resolveSkills(Set<String> names) {
        List<Skill> found = skills.findByNameIn(names);
        if (found.size() != names.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown skill in the list");
        }
        return new HashSet<>(found);
    }

    private AssociateDto save(Associate associate, AssociateRequest request) {
        associate.setEmployeeId(request.employeeId().trim());
        associate.setFullName(request.fullName().trim());
        associate.setExperienceYears(request.experienceYears());
        associate.setAvailableFrom(request.availableFrom());
        associate.setSkills(resolveSkills(request.skills()));
        return AssociateDto.from(associates.save(associate));
    }

    private Associate find(Long id) {
        return associates.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Associate not found"));
    }
}