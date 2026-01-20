package com.campusconnect.service;

import com.campusconnect.dto.request.ApplyJobRequest;
import com.campusconnect.dto.response.ApplicationResponse;
import com.campusconnect.exception.BadRequestException;
import com.campusconnect.exception.NotFoundException;
import com.campusconnect.model.Application;
import com.campusconnect.model.JobDrive;
import com.campusconnect.model.Student;
import com.campusconnect.repository.ApplicationRepository;
import com.campusconnect.repository.JobDriveRepository;
import com.campusconnect.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Application Service - Handles job applications (One-Click Apply).
 * 
 * Implements PRD Flow: Eligibility Check + Verification Check
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationService {
    
    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final JobDriveRepository jobDriveRepository;
    private final ATSService atsService;
    
    /**
     * One-Click Apply - As per PRD Section 4, Module A
     * 
     * Logic:
     * 1. Check if student is verified (CRITICAL - PRD requirement)
     * 2. Check eligibility criteria (CGPA, 10th, 12th, backlogs, branch)
     * 3. Create application with ATS score
     */
    @Transactional
    public ApplicationResponse applyForJob(Long studentId, Long jobId, ApplyJobRequest request, String collegeId) {
        Student student = studentRepository.findByIdAndCollegeId(studentId, collegeId)
            .orElseThrow(() -> new NotFoundException("Student not found"));
        
        JobDrive job = jobDriveRepository.findByIdAndCollegeId(jobId, collegeId)
            .orElseThrow(() -> new NotFoundException("Job drive not found"));
        
        // CRITICAL CHECK 1: Verification status (PRD requirement)
        if (!student.getIsVerified()) {
            throw new BadRequestException("Profile not verified by Moderator yet. Please wait for verification.");
        }
        
        // Check if already applied
        if (applicationRepository.existsByStudentIdAndJobDriveIdAndCollegeId(studentId, jobId, collegeId)) {
            throw new BadRequestException("You have already applied for this job");
        }
        
        // Check if job is open
        if (job.getStatus() != JobDrive.JobStatus.OPEN) {
            throw new BadRequestException("This job drive is no longer accepting applications");
        }
        
        // Check if student is already placed
        if (student.getIsPlaced()) {
            throw new BadRequestException("You have already been placed in another company");
        }
        
        // ELIGIBILITY CHECK: As per PRD criteria
        validateEligibility(student, job);
        
        // Calculate ATS score if resume exists
        Integer atsScore = 0;
        String atsKeywords = null;
        if (student.getResumeUrl() != null && job.getJobDescription() != null) {
            var atsResult = atsService.calculateATSScore(student.getResumeUrl(), job.getJobDescription());
            atsScore = atsResult.score();
            atsKeywords = String.join(",", atsResult.matchedKeywords());
        }
        
        Application application = Application.builder()
            .student(student)
            .jobDrive(job)
            .appliedAt(LocalDateTime.now())
            .status(Application.ApplicationStatus.APPLIED)
            .atsScore(atsScore)
            .atsKeywordsMatched(atsKeywords)
            .resumeSnapshotUrl(student.getResumeUrl())
            .collegeId(collegeId)
            .build();
        
        application = applicationRepository.save(application);
        log.info("Student {} applied for job {} with ATS score {}", studentId, jobId, atsScore);
        
        return mapToResponse(application);
    }
    
    /**
     * Validate student eligibility against job criteria
     */
    private void validateEligibility(Student student, JobDrive job) {
        StringBuilder errors = new StringBuilder();
        
        // CGPA check - use compareTo for BigDecimal
        if (job.getCriteriaCgpa() != null && student.getCurrentCgpa().compareTo(job.getCriteriaCgpa()) < 0) {
            errors.append(String.format("CGPA requirement not met (Required: %.2f, Your CGPA: %.2f). ", 
                job.getCriteriaCgpa(), student.getCurrentCgpa()));
        }
        
        // 10th percentage check - use compareTo for BigDecimal
        if (job.getCriteria10th() != null && student.getTenthPercentage().compareTo(job.getCriteria10th()) < 0) {
            errors.append(String.format("10th percentage requirement not met (Required: %.2f%%, Yours: %.2f%%). ", 
                job.getCriteria10th(), student.getTenthPercentage()));
        }
        
        // 12th percentage check - use compareTo for BigDecimal
        if (job.getCriteria12th() != null && student.getTwelfthPercentage().compareTo(job.getCriteria12th()) < 0) {
            errors.append(String.format("12th percentage requirement not met (Required: %.2f%%, Yours: %.2f%%). ", 
                job.getCriteria12th(), student.getTwelfthPercentage()));
        }
        
        // Active backlogs check
        if (job.getMaxActiveBacklogs() != null && student.getActiveBacklogs() > job.getMaxActiveBacklogs()) {
            errors.append(String.format("Too many active backlogs (Max allowed: %d, Yours: %d). ", 
                job.getMaxActiveBacklogs(), student.getActiveBacklogs()));
        }
        
        // Branch check
        List<String> eligibleBranches = job.getEligibleBranchesList();
        if (!eligibleBranches.isEmpty() && student.getBranch() != null && 
            !eligibleBranches.contains(student.getBranch().toUpperCase())) {
            errors.append(String.format("Your branch (%s) is not eligible for this position. ", student.getBranch()));
        }
        
        if (!errors.isEmpty()) {
            throw new BadRequestException("Eligibility criteria not met: " + errors.toString().trim());
        }
    }
    
    public Page<ApplicationResponse> getStudentApplications(Long studentId, String collegeId, Pageable pageable) {
        return applicationRepository.findByStudentIdAndCollegeId(studentId, collegeId, pageable)
            .map(this::mapToResponse);
    }
    
    public Page<ApplicationResponse> getJobApplications(Long jobId, String collegeId, Pageable pageable) {
        return applicationRepository.findByJobDriveIdAndCollegeId(jobId, collegeId, pageable)
            .map(this::mapToResponse);
    }
    
    @Transactional
    public ApplicationResponse updateApplicationStatus(Long applicationId, Application.ApplicationStatus status, 
            String notes, String collegeId) {
        Application application = applicationRepository.findByIdAndCollegeId(applicationId, collegeId)
            .orElseThrow(() -> new NotFoundException("Application not found"));
        
        application.setStatus(status);
        if (notes != null) {
            application.setAdminNotes(notes);
        }
        
        // If placed, update student status
        if (status == Application.ApplicationStatus.PLACED) {
            Student student = application.getStudent();
            student.setIsPlaced(true);
            studentRepository.save(student);
            log.info("Student {} marked as placed via application {}", student.getId(), applicationId);
        }
        
        application = applicationRepository.save(application);
        return mapToResponse(application);
    }
    
    private ApplicationResponse mapToResponse(Application app) {
        return ApplicationResponse.builder()
            .id(app.getId())
            .studentId(app.getStudent().getId())
            .studentName(app.getStudent().getFullName())
            .studentEmail(app.getStudent().getEmail())
            .jobDriveId(app.getJobDrive().getId())
            .companyName(app.getJobDrive().getCompanyName())
            .jobTitle(app.getJobDrive().getJobTitle())
            .appliedAt(app.getAppliedAt())
            .status(app.getStatus().name())
            .atsScore(app.getAtsScore())
            .atsKeywordsMatched(app.getAtsKeywordsMatched())
            .resumeSnapshotUrl(app.getResumeSnapshotUrl())
            .build();
    }
}
