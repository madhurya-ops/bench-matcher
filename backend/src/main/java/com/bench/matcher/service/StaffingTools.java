package com.bench.matcher.service;

import com.bench.matcher.dto.Dtos.AssociateDto;
import com.bench.matcher.dto.Dtos.BenchSummary;
import com.bench.matcher.dto.Dtos.MatchDto;
import com.bench.matcher.dto.Dtos.ProjectDto;
import java.time.LocalDate;
import java.util.List;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/** The only things the chatbot can do. All of them read; none of them change data. */
@Component
public class StaffingTools {
    private final AssociateService associates;
    private final ProjectService projects;

    public StaffingTools(AssociateService associates, ProjectService projects) {
        this.associates = associates;
        this.projects = projects;
    }

    @Tool(description = "Find associates on the bench by skill, availability date and experience")
    public List<AssociateDto> findAssociates(
            @ToolParam(description = "One skill, e.g. Java. Leave empty for any skill", required = false) String skill,
            @ToolParam(description = "Free on or before this date, as yyyy-MM-dd", required = false) String freeBy,
            @ToolParam(description = "Minimum years of experience", required = false) Integer minYears) {
        LocalDate date = freeBy == null || freeBy.isBlank() ? null : LocalDate.parse(freeBy.trim());
        return associates.search(skill, date, minYears == null ? 0 : minYears);
    }

    @Tool(description = "List all projects with their ids, required skills and start dates")
    public List<ProjectDto> listProjects() {
        return projects.list();
    }

    @Tool(description = "Get the top 5 ranked associates for a project. Call listProjects first to get the id")
    public List<MatchDto> matchProject(@ToolParam(description = "The project id") Long projectId) {
        return projects.matches(projectId).stream().limit(5).toList();
    }

    @Tool(description = "Count associates who are on the bench, selected and allocated")
    public BenchSummary getBenchSummary() {
        return associates.summary();
    }
}