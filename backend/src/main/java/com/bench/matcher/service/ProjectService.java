package com.bench.matcher.service;

import com.bench.matcher.dto.Dtos.AssociateDto;
import com.bench.matcher.dto.Dtos.MatchDto;
import com.bench.matcher.dto.Dtos.ProjectDto;
import com.bench.matcher.dto.Dtos.ProjectRequest;
import com.bench.matcher.dto.Dtos.SelectionDto;
import com.bench.matcher.model.AppUser;
import com.bench.matcher.model.Associate;
import com.bench.matcher.model.AssociateStatus;
import com.bench.matcher.model.Project;
import com.bench.matcher.model.Selection;
import com.bench.matcher.repo.AssociateRepository;
import com.bench.matcher.repo.ProjectRepository;
import com.bench.matcher.repo.SelectionRepository;
import com.bench.matcher.repo.UserRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ProjectService {
    private final ProjectRepository projects;
    private final AssociateRepository associates;
    private final SelectionRepository selections;
    private final UserRepository users;
    private final AssociateService associateService;

    public ProjectService(ProjectRepository projects, AssociateRepository associates,
                          SelectionRepository selections, UserRepository users,
                          AssociateService associateService) {
        this.projects = projects;
        this.associates = associates;
        this.selections = selections;
        this.users = users;
        this.associateService = associateService;
    }

    @Transactional(readOnly = true)
    public List<ProjectDto> list() {
        return projects.findAll(Sort.by("startDate")).stream().map(ProjectDto::from).toList();
    }

    public ProjectDto create(ProjectRequest request, String username) {
        Project project = new Project();
        project.setName(request.name().trim());
        project.setMinExperience(request.minExperience());
        project.setStartDate(request.startDate());
        project.setSkills(associateService.resolveSkills(request.skills()));
        project.setCreatedBy(user(username));
        return ProjectDto.from(projects.save(project));
    }

    /** Ranks everyone on the bench who has at least one required skill. */
    @Transactional(readOnly = true)
    public List<MatchDto> matches(Long projectId) {
        Project project = find(projectId);
        List<String> required = ProjectDto.from(project).skills();
        List<MatchDto> result = new ArrayList<>();

        for (AssociateDto a : associateService.list(AssociateStatus.ON_BENCH)) {
            List<String> matched = required.stream().filter(a.skills()::contains).toList();
            if (matched.isEmpty()) {
                continue;
            }
            List<String> missing = required.stream().filter(s -> !a.skills().contains(s)).toList();
            int score = MatchScorer.score(matched.size(), required.size(), a.experienceYears(),
                    project.getMinExperience(), a.availableFrom(), project.getStartDate());
            result.add(new MatchDto(a, score, matched, missing));
        }
        result.sort(Comparator.comparingInt(MatchDto::score).reversed());
        return result;
    }

    /** The manager posts a selection: either everyone in it is selected, or no one is. */
    public List<SelectionDto> select(Long projectId, Set<Long> associateIds, String username) {
        Project project = find(projectId);
        if (!project.getCreatedBy().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only select associates for your own projects");
        }
        List<Associate> chosen = associates.lockByIds(associateIds);
        if (chosen.size() != associateIds.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Associate not found");
        }
        AppUser manager = user(username);
        List<SelectionDto> result = new ArrayList<>();
        for (Associate associate : chosen) {
            if (associate.getStatus() != AssociateStatus.ON_BENCH) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        associate.getFullName() + " has already been selected");
            }
            associate.setStatus(AssociateStatus.SELECTED);
            result.add(SelectionDto.from(selections.save(new Selection(project, associate, manager))));
        }
        return result;
    }

    private Project find(Long id) {
        return projects.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private AppUser user(String username) {
        return users.findByUsername(username).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unknown user"));
    }
}