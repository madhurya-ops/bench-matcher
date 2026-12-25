package com.bench.matcher.dto;

import com.bench.matcher.model.Associate;
import com.bench.matcher.model.Project;
import com.bench.matcher.model.Selection;
import com.bench.matcher.model.Skill;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/** The JSON structure that goes in and out of the API. */
public final class Dtos {
    private Dtos() { }

    // ---- Browser response ----
    public record LoginRequest(@NotBlank String username, @NotBlank String password) { }

    public record AssociateRequest(
            @NotBlank @Size(max = 20) String employeeId,
            @NotBlank @Size(max = 100) String fullName,
            @Min(0) int experienceYears,
            @NotNull LocalDate availableFrom,
            @NotEmpty Set<String> skills) { }

    public record ProjectRequest(
            @NotBlank @Size(max = 100) String name,
            @Min(0) int minExperience,
            @NotNull LocalDate startDate,
            @NotEmpty Set<String> skills) { }

    public record SelectionRequest(@NotEmpty Set<@NotNull Long> associateIds) { }

    public record ChatRequest(@NotBlank @Size(max = 500) String message) { }

    // ---- API response ----
    public record LoginResponse(String token, String fullName, String role) { }

    public record AssociateDto(Long id, String employeeId, String fullName, int experienceYears,
                               LocalDate availableFrom, String status, List<String> skills) {
        public static AssociateDto from(Associate a) {
            return new AssociateDto(a.getId(), a.getEmployeeId(), a.getFullName(), a.getExperienceYears(),
                    a.getAvailableFrom(), a.getStatus().name(), names(a.getSkills()));
        }
    }

    public record ProjectDto(Long id, String name, int minExperience, LocalDate startDate,
                             String createdBy, List<String> skills) {
        public static ProjectDto from(Project p) {
            return new ProjectDto(p.getId(), p.getName(), p.getMinExperience(), p.getStartDate(),
                    p.getCreatedBy().getUsername(), names(p.getSkills()));
        }
    }

    public record MatchDto(AssociateDto associate, int score, List<String> matchedSkills,
                           List<String> missingSkills) { }

    public record SelectionDto(Long id, String projectName, String selectedBy, Instant selectedAt,
                               AssociateDto associate) {
        public static SelectionDto from(Selection s) {
            return new SelectionDto(s.getId(), s.getProject().getName(), s.getSelectedBy().getFullName(),
                    s.getSelectedAt(), AssociateDto.from(s.getAssociate()));
        }
    }

    public record BenchSummary(long onBench, long selected, long allocated) { }

    public record ChatResponse(String reply) { }

    private static List<String> names(Set<Skill> skills) {
        return skills.stream().map(Skill::getName).sorted().toList();
    }
}