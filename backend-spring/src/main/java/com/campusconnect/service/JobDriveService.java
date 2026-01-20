package com.campusconnect.service;

import com.campusconnect.dto.request.CreateJobDriveRequest;
import com.campusconnect.dto.response.JobDriveResponse;
import com.campusconnect.exception.NotFoundException;
import com.campusconnect.model.JobDrive;
import com.campusconnect.model.Student;
import com.campusconnect.repository.JobDriveRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Job Drive Service - Manages placement drives.
 * 
 * As per PRD: Handles job postings with eligibility criteria.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class JobDriveService {
    
    private final JobDriveRepository jobDriveRepository;
    
    @Transactional
    public JobDriveResponse createJobDrive(CreateJobDriveRequest request, Long createdBy, String collegeId) {
        JobDrive job = JobDrive.builder()
            .companyName(request.getCompanyName())
            .companyLogoUrl(request.getCompanyLogoUrl())
            .companyWebsite(request.getCompanyWebsite())
            .jobTitle(request.getJobTitle())
            .jobDescription(request.getJobDescription())
            .jobType(JobDrive.JobType.valueOf(request.getJobType()))
            .location(request.getLocation())
            .salary(request.getSalary())
            .currency(request.getCurrency() != null ? request.getCurrency() : "INR")
            .criteria10th(request.getCriteria10th())
            .criteria12th(request.getCriteria12th())
            .criteriaCgpa(request.getCriteriaCgpa())
            .maxActiveBacklogs(request.getMaxActiveBacklogs())
            .eligibleBranches(String.join(",", request.getEligibleBranches()))
            .registrationDeadline(request.getRegistrationDeadline())
            .driveDate(request.getDriveDate())
            .driveLink(request.getDriveLink())
            .status(JobDrive.JobStatus.OPEN)
            .createdBy(createdBy)
            .collegeId(collegeId)
            .build();
        
        job = jobDriveRepository.save(job);
        log.info("Job drive created: {} at {} by admin {}", job.getJobTitle(), job.getCompanyName(), createdBy);
        
        return mapToResponse(job);
    }
    
    public JobDriveResponse getJobDrive(Long jobId, String collegeId) {
        JobDrive job = jobDriveRepository.findByIdAndCollegeId(jobId, collegeId)
            .orElseThrow(() -> new NotFoundException("Job drive not found"));
        
        return mapToResponse(job);
    }
    
    public Page<JobDriveResponse> getOpenJobs(String collegeId, Pageable pageable) {
        return jobDriveRepository.findByCollegeIdAndStatus(collegeId, JobDrive.JobStatus.OPEN, pageable)
            .map(this::mapToResponse);
    }
    
    public Page<JobDriveResponse> getAllJobs(String collegeId, Pageable pageable) {
        return jobDriveRepository.findByCollegeId(collegeId, pageable)
            .map(this::mapToResponse);
    }
    
    /**
     * Get eligible jobs for a student based on their profile.
     * 
     * As per PRD: Filter by CGPA, 10th, 12th, backlogs.
     * Branch filtering can be done post-query if needed.
     */
    public Page<JobDriveResponse> getEligibleJobsForStudent(Student student, String collegeId, Pageable pageable) {
        return jobDriveRepository.findEligibleJobs(
            collegeId,
            student.getCurrentCgpa(),
            student.getTenthPercentage(),
            student.getTwelfthPercentage(),
            student.getActiveBacklogs(),
            pageable
        ).map(this::mapToResponse);
    }
    
    @Transactional
    public JobDriveResponse updateJobStatus(Long jobId, JobDrive.JobStatus status, String collegeId) {
        JobDrive job = jobDriveRepository.findByIdAndCollegeId(jobId, collegeId)
            .orElseThrow(() -> new NotFoundException("Job drive not found"));
        
        job.setStatus(status);
        job = jobDriveRepository.save(job);
        log.info("Job drive {} status updated to {}", jobId, status);
        
        return mapToResponse(job);
    }
    
    @Transactional
    public JobDriveResponse updateJobDrive(Long jobId, CreateJobDriveRequest request, String collegeId) {
        JobDrive job = jobDriveRepository.findByIdAndCollegeId(jobId, collegeId)
            .orElseThrow(() -> new NotFoundException("Job drive not found"));
        
        job.setCompanyName(request.getCompanyName());
        job.setCompanyLogoUrl(request.getCompanyLogoUrl());
        job.setCompanyWebsite(request.getCompanyWebsite());
        job.setJobTitle(request.getJobTitle());
        job.setJobDescription(request.getJobDescription());
        job.setJobType(JobDrive.JobType.valueOf(request.getJobType()));
        job.setLocation(request.getLocation());
        job.setSalary(request.getSalary());
        job.setCriteria10th(request.getCriteria10th());
        job.setCriteria12th(request.getCriteria12th());
        job.setCriteriaCgpa(request.getCriteriaCgpa());
        job.setMaxActiveBacklogs(request.getMaxActiveBacklogs());
        job.setEligibleBranches(String.join(",", request.getEligibleBranches()));
        job.setRegistrationDeadline(request.getRegistrationDeadline());
        job.setDriveDate(request.getDriveDate());
        job.setDriveLink(request.getDriveLink());
        
        job = jobDriveRepository.save(job);
        log.info("Job drive {} updated", jobId);
        
        return mapToResponse(job);
    }
    
    @Transactional
    public void deleteJobDrive(Long jobId, String collegeId) {
        JobDrive job = jobDriveRepository.findByIdAndCollegeId(jobId, collegeId)
            .orElseThrow(() -> new NotFoundException("Job drive not found"));
        
        jobDriveRepository.delete(job);
        log.info("Job drive {} deleted", jobId);
    }
    
    private JobDriveResponse mapToResponse(JobDrive job) {
        return JobDriveResponse.builder()
            .id(job.getId())
            .companyName(job.getCompanyName())
            .companyLogoUrl(job.getCompanyLogoUrl())
            .companyWebsite(job.getCompanyWebsite())
            .jobTitle(job.getJobTitle())
            .jobDescription(job.getJobDescription())
            .jobType(job.getJobType().name())
            .location(job.getLocation())
            .salary(job.getSalary())
            .currency(job.getCurrency())
            .criteria10th(job.getCriteria10th())
            .criteria12th(job.getCriteria12th())
            .criteriaCgpa(job.getCriteriaCgpa())
            .maxActiveBacklogs(job.getMaxActiveBacklogs())
            .eligibleBranches(job.getEligibleBranchesList())
            .registrationDeadline(job.getRegistrationDeadline())
            .driveDate(job.getDriveDate())
            .driveLink(job.getDriveLink())
            .status(job.getStatus().name())
            .applicationCount(job.getApplicationCount())
            .createdAt(job.getCreatedAt())
            .build();
    }
}
