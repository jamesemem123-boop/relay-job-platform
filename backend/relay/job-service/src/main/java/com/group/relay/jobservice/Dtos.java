package com.group.relay.jobservice;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

public class Dtos {

    public record JobRequest(
            @NotBlank String title,
            @NotBlank String company,
            @NotBlank @Size(max = 4000) String description,
            @NotBlank String location,
            @NotNull @Min(0) Integer experienceYears,
            @NotNull @Min(0) Long salary,
            List<String> skills) {
    }

    public record JobResponse(Long id, Long recruiterId, String title, String company, String description,
                              String location, Integer experienceYears, Long salary, List<String> skills,
                              JobStatus status, Instant createdAt, Instant updatedAt, Instant publishedAt) {
        static JobResponse from(Job j) {
            List<String> skills = (j.getSkills() == null || j.getSkills().isBlank())
                    ? List.of()
                    : Arrays.stream(j.getSkills().split(",")).map(String::trim).toList();
            return new JobResponse(j.getId(), j.getRecruiterId(), j.getTitle(), j.getCompany(),
                    j.getDescription(), j.getLocation(), j.getExperienceYears(), j.getSalary(), skills,
                    j.getStatus(), j.getCreatedAt(), j.getUpdatedAt(), j.getPublishedAt());
        }
    }

    public record PagedJobs(List<JobResponse> items, int page, int size, long totalItems, int totalPages) {
    }
}
