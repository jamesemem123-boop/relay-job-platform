package com.group.relay.jobservice;

import com.group.relay.jobservice.Dtos.*;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobRepository jobs;
    private final MeterRegistry metrics;

    public JobController(JobRepository jobs, MeterRegistry metrics) {
        this.jobs = jobs;
        this.metrics = metrics;
    }

    // ---------- Public: search and view ----------

    @GetMapping
    public PagedJobs search(@RequestParam(name = "keyword", defaultValue = "") String keyword,
                            @RequestParam(name = "location", defaultValue = "") String location,
                            @RequestParam(name = "skill", defaultValue = "") String skill,
                            @RequestParam(name = "maxExperience", defaultValue = "100") int maxExperience,
                            @RequestParam(name = "minSalary", defaultValue = "0") long minSalary,
                            @RequestParam(name = "page", defaultValue = "0") int page,
                            @RequestParam(name = "size", defaultValue = "10") int size) {
        PageRequest paging = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by("createdAt").descending());
        Page<Job> result = jobs.search(JobStatus.PUBLISHED, keyword.trim().toLowerCase(),
                location.trim().toLowerCase(), skill.trim().toLowerCase(), maxExperience, minSalary, paging);
        metrics.counter("relay.jobs.searches").increment();
        return new PagedJobs(result.getContent().stream().map(JobResponse::from).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @GetMapping("/{id}")
    public JobResponse get(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        Job job = find(id);
        boolean owner = jwt != null && job.getRecruiterId().equals(Long.valueOf(jwt.getSubject()));
        if (job.getStatus() != JobStatus.PUBLISHED && !owner) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found");
        }
        return JobResponse.from(job);
    }

    // ---------- Recruiter only ----------

    @GetMapping("/mine")
    public List<JobResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return jobs.findByRecruiterIdOrderByCreatedAtDesc(Long.valueOf(jwt.getSubject()))
                .stream().map(JobResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody JobRequest request) {
        Job job = new Job();
        job.setRecruiterId(Long.valueOf(jwt.getSubject()));
        apply(job, request);
        metrics.counter("relay.jobs.created").increment();
        return JobResponse.from(jobs.save(job));
    }

    @PutMapping("/{id}")
    public JobResponse update(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt,
                              @Valid @RequestBody JobRequest request) {
        Job job = owned(id, jwt);
        if (job.getStatus() == JobStatus.CLOSED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A closed job cannot be edited");
        }
        apply(job, request);
        return JobResponse.from(jobs.save(job));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        jobs.delete(owned(id, jwt));
    }

    @PostMapping("/{id}/publish")
    public JobResponse publish(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        Job job = owned(id, jwt);
        if (job.getStatus() != JobStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only a draft job can be published");
        }
        job.setStatus(JobStatus.PUBLISHED);
        job.setPublishedAt(Instant.now());
        metrics.counter("relay.jobs.published").increment();
        return JobResponse.from(jobs.save(job));
    }

    @PostMapping("/{id}/close")
    public JobResponse close(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        Job job = owned(id, jwt);
        if (job.getStatus() != JobStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only a published job can be closed");
        }
        job.setStatus(JobStatus.CLOSED);
        return JobResponse.from(jobs.save(job));
    }

    // ---------- helpers ----------

    private Job find(Long id) {
        return jobs.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
    }

    private Job owned(Long id, Jwt jwt) {
        Job job = find(id);
        if (!job.getRecruiterId().equals(Long.valueOf(jwt.getSubject()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This job belongs to another recruiter");
        }
        return job;
    }

    private void apply(Job job, JobRequest r) {
        job.setTitle(r.title().trim());
        job.setCompany(r.company().trim());
        job.setDescription(r.description().trim());
        job.setLocation(r.location().trim());
        job.setExperienceYears(r.experienceYears());
        job.setSalary(r.salary());
        job.setSkills(r.skills() == null ? null
                : String.join(",", r.skills().stream().map(String::trim).filter(s -> !s.isEmpty()).toList()));
    }
}
