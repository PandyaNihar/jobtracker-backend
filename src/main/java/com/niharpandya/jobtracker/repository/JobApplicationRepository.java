
package com.niharpandya.jobtracker.repository;

import com.niharpandya.jobtracker.entity.JobApplication;
import com.niharpandya.jobtracker.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDate;

public interface JobApplicationRepository
        extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByStatus(JobStatus status);

    List<JobApplication> findByCompanyName(String companyName);

    long countByStatus(JobStatus status);

    List<JobApplication> findByAppliedDate(LocalDate appliedDate);

    List<JobApplication> findByJobTitle(String jobTitle);

    List<JobApplication> findByCompanyNameContainingIgnoreCase(String companyName);

    List<JobApplication> findByCompanyNameContainingIgnoreCaseAndStatus(
            String companyName, JobStatus status);
}
