package com.campusconnect.service;

import com.campusconnect.dto.response.StudentResponse;
import com.campusconnect.model.JobDrive;
import com.campusconnect.model.Student;
import com.campusconnect.repository.JobDriveRepository;
import com.campusconnect.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class EligibilityService {
    
    private final StudentRepository studentRepository;
    private final JobDriveRepository jobDriveRepository;
    
    /**
     * Check if a student is eligible for a job drive
     */
    public EligibilityResult checkEligibility(Long studentId, Long jobDriveId, String collegeId) {
        Student student = studentRepository.findById(studentId)
                .filter(s -> s.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        
        JobDrive jobDrive = jobDriveRepository.findById(jobDriveId)
                .filter(j -> j.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new IllegalArgumentException("Job drive not found"));
        
        return checkStudentEligibility(student, jobDrive);
    }
    
    /**
     * Get all eligible students for a job drive
     */
    public List<StudentResponse> getEligibleStudents(Long jobDriveId, String collegeId) {
        JobDrive jobDrive = jobDriveRepository.findById(jobDriveId)
                .filter(j -> j.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new IllegalArgumentException("Job drive not found"));
        
        List<Student> allStudents = studentRepository.findByCollegeIdAndIsVerifiedTrue(collegeId);
        
        return allStudents.stream()
                .filter(student -> checkStudentEligibility(student, jobDrive).isEligible())
                .map(StudentResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get ineligible students with reasons
     */
    public List<IneligibleStudent> getIneligibleStudents(Long jobDriveId, String collegeId) {
        JobDrive jobDrive = jobDriveRepository.findById(jobDriveId)
                .filter(j -> j.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new IllegalArgumentException("Job drive not found"));
        
        List<Student> allStudents = studentRepository.findByCollegeIdAndIsVerifiedTrue(collegeId);
        List<IneligibleStudent> ineligible = new ArrayList<>();
        
        for (Student student : allStudents) {
            EligibilityResult result = checkStudentEligibility(student, jobDrive);
            if (!result.isEligible()) {
                ineligible.add(IneligibleStudent.builder()
                        .student(StudentResponse.fromEntity(student))
                        .reasons(result.getReasons())
                        .build());
            }
        }
        
        return ineligible;
    }
    
    /**
     * Check eligibility for a specific student against a job drive
     */
    private EligibilityResult checkStudentEligibility(Student student, JobDrive jobDrive) {
        List<String> reasons = new ArrayList<>();
        
        // Check if student profile is complete
        if (!isProfileComplete(student)) {
            reasons.add("Profile is incomplete");
        }
        
        // Check CGPA
        if (jobDrive.getMinCgpa() != null && student.getCgpa() != null) {
            if (student.getCgpa().compareTo(jobDrive.getMinCgpa()) < 0) {
                reasons.add("CGPA " + student.getCgpa() + " is below minimum " + jobDrive.getMinCgpa());
            }
        }
        
        // Check percentage
        if (jobDrive.getMinPercentage() != null && student.getPercentage() != null) {
            if (student.getPercentage().compareTo(jobDrive.getMinPercentage()) < 0) {
                reasons.add("Percentage " + student.getPercentage() + "% is below minimum " + jobDrive.getMinPercentage() + "%");
            }
        }
        
        // Check backlogs
        if (jobDrive.getMaxBacklogs() != null && student.getActiveBacklogs() != null) {
            if (student.getActiveBacklogs() > jobDrive.getMaxBacklogs()) {
                reasons.add("Active backlogs " + student.getActiveBacklogs() + " exceed maximum " + jobDrive.getMaxBacklogs());
            }
        }
        
        // Check branch
        if (jobDrive.getEligibleBranches() != null && !jobDrive.getEligibleBranches().isEmpty()) {
            if (student.getBranch() == null || !jobDrive.getEligibleBranches().contains(student.getBranch())) {
                reasons.add("Branch " + student.getBranch() + " is not eligible");
            }
        }
        
        // Check placement status
        String placementStatus = student.getPlacementStatus();
        if (placementStatus != null) {
            if ("BARRED".equals(placementStatus)) {
                reasons.add("Student is barred from placements");
            }
            if ("OPTED_OUT".equals(placementStatus)) {
                reasons.add("Student has opted out of placements");
            }
            if ("PLACED".equals(placementStatus) && !isEligibleForMoreOffers(student, jobDrive)) {
                reasons.add("Student is already placed and not eligible for more offers");
            }
        }
        
        // Check gender criteria if specified
        if (jobDrive.getEligibleGenders() != null && !jobDrive.getEligibleGenders().isEmpty()) {
            if (student.getGender() == null || !jobDrive.getEligibleGenders().contains(student.getGender())) {
                reasons.add("Gender criteria not met");
            }
        }
        
        return EligibilityResult.builder()
                .eligible(reasons.isEmpty())
                .reasons(reasons)
                .studentId(student.getId())
                .jobDriveId(jobDrive.getId())
                .build();
    }
    
    /**
     * Check if profile is complete enough for placement
     */
    private boolean isProfileComplete(Student student) {
        return student.getFullName() != null && !student.getFullName().isEmpty()
                && student.getEmail() != null && !student.getEmail().isEmpty()
                && student.getBranch() != null && !student.getBranch().isEmpty()
                && student.getPhone() != null && !student.getPhone().isEmpty()
                && student.getCgpa() != null;
    }
    
    /**
     * Check if placed student can apply for more offers (dream/super dream)
     */
    private boolean isEligibleForMoreOffers(Student student, JobDrive jobDrive) {
        String currentPlacementType = student.getPlacementType();
        String jobType = jobDrive.getDriveType();
        
        if (currentPlacementType == null || jobType == null) {
            return false;
        }
        
        // Super dream company - anyone placed can apply
        if ("SUPER_DREAM".equals(jobType)) {
            return true;
        }
        
        // Dream company - only normal placed can apply
        if ("DREAM".equals(jobType)) {
            return "NORMAL".equals(currentPlacementType);
        }
        
        // Normal company - only if not placed
        return false;
    }
    
    // Inner classes for results
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class EligibilityResult {
        private boolean eligible;
        private List<String> reasons;
        private Long studentId;
        private Long jobDriveId;
    }
    
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class IneligibleStudent {
        private StudentResponse student;
        private List<String> reasons;
    }
}
