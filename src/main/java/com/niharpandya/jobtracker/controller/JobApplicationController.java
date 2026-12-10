
package com.niharpandya.jobtracker.controller;

import com.niharpandya.jobtracker.entity.JobApplication;
import com.niharpandya.jobtracker.repository.JobApplicationRepository;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import jakarta.validation.Valid;
import com.niharpandya.jobtracker.exception.ResourceNotFoundException;
import com.niharpandya.jobtracker.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import java.time.LocalDate;
import org.springframework.http.ResponseEntity;
import com.niharpandya.jobtracker.repository.JobStatusHistoryRepository;
import com.niharpandya.jobtracker.entity.JobStatusHistory;
import java.time.LocalDateTime;
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "https://jobtracker-frontend-navy.vercel.app"
})
public class JobApplicationController {

    private final JobApplicationRepository repository;
    private final JobStatusHistoryRepository historyRepository;

    public JobApplicationController(
            JobApplicationRepository repository,
            JobStatusHistoryRepository historyRepository) {

        this.repository = repository;
        this.historyRepository = historyRepository;
    }

    // Add a new job application
    @PostMapping
    public JobApplication addJob(
            @Valid @RequestBody JobApplication job) {

        return repository.save(job);
    }

    // Get all job applications

    @GetMapping
    public Map<String, Object> getAllJobs(
            @PageableDefault(size = 5, sort = "id")
            Pageable pageable) {

        Page<JobApplication> result = repository.findAll(pageable);

        return Map.of(
                "content", result.getContent(),
                "page", Map.of(
                        "number", result.getNumber(),
                        "size", result.getSize(),
                        "totalElements", result.getTotalElements(),
                        "totalPages", result.getTotalPages()
                )
        );
    }


    // Get one job application by ID
    @GetMapping("/{id}")
    public JobApplication getJobById(@PathVariable Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Job application not found"
                ));
    }


    @GetMapping("/status/{status}")
    public List<JobApplication> getJobsByStatus(
            @PathVariable JobStatus status) {
        return repository.findByStatus(status);
    }

    @GetMapping("/company/{companyName}")
    public List<JobApplication> getJobsByCompany(
            @PathVariable String companyName) {

        return repository.findByCompanyName(companyName);
    }


    @GetMapping("/dashboard")
    public Map<String, Long> getDashboardSummary() {

        Map<String, Long> summary = new HashMap<>();

        summary.put("totalApplications", repository.count());
        summary.put("applied", repository.countByStatus(JobStatus.APPLIED));
        summary.put("interview", repository.countByStatus(JobStatus.INTERVIEW));
        summary.put("selected", repository.countByStatus(JobStatus.SELECTED));
        summary.put("rejected", repository.countByStatus(JobStatus.REJECTED));
        return summary;
    }




    @PutMapping("/{id}")
    public JobApplication updateJob(
            @PathVariable Long id,
           @Valid @RequestBody JobApplication updatedJob) {

        JobApplication existingJob = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Job application not found"
                ));

        existingJob.setCompanyName(updatedJob.getCompanyName());
        existingJob.setJobTitle(updatedJob.getJobTitle());
        existingJob.setStatus(updatedJob.getStatus());
        existingJob.setAppliedDate(updatedJob.getAppliedDate());
        existingJob.setNotes(updatedJob.getNotes());

        return repository.save(existingJob);
    }

    @DeleteMapping("/{id}")
    public String deleteJob(@PathVariable Long id) {

        if (!repository.existsById(id)) {
            return "Job application not found!";
        }

        repository.deleteById(id);

        return "Job application deleted successfully!";
    }

    @GetMapping("/date/{date}")
    public List<JobApplication> getJobsByDate(
            @PathVariable LocalDate date) {
        return repository.findByAppliedDate(date);
    }

    @GetMapping("/title/{jobTitle}")
    public List<JobApplication> getJobsByTitle(
            @PathVariable String jobTitle) {
        return repository.findByJobTitle(jobTitle);
    }

    @GetMapping("/search")
    public List<JobApplication> searchByCompany(
            @RequestParam String company) {
        return repository.findByCompanyNameContainingIgnoreCase(company);
    }

    @GetMapping("/filter")
    public List<JobApplication> filterJobs(
            @RequestParam String company,
            @RequestParam JobStatus status) {

        return repository
                .findByCompanyNameContainingIgnoreCaseAndStatus(company, status);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<JobApplication> updateJobStatus(
            @PathVariable Long id,
            @RequestBody Map<String, JobStatus> request) {

        JobApplication existingJob = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Job application not found"
                ));

        JobStatus newStatus = request.get("status");

        if (newStatus == null) {
            throw new IllegalArgumentException("Status is required");
        }

        JobStatus oldStatus = existingJob.getStatus();

        if (oldStatus != newStatus) {

            JobStatusHistory history = new JobStatusHistory();

            history.setJobApplication(existingJob);
            history.setOldStatus(oldStatus);
            history.setNewStatus(newStatus);
            history.setChangedAt(LocalDateTime.now());

            historyRepository.save(history);

            existingJob.setStatus(newStatus);
            repository.save(existingJob);
        }

        return ResponseEntity.ok(existingJob);
    }

    @GetMapping("/{id}/history")
    public List<JobStatusHistory> getJobHistory(@PathVariable Long id) {

        // Check whether the job application exists
        repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Job application not found"));

        // Return history, newest change first
        return historyRepository
                .findByJobApplicationIdOrderByChangedAtDesc(id);
    }

}
