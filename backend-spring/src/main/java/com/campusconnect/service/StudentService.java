package com.campusconnect.service;

import com.campusconnect.dto.request.StudentRegistrationRequest;
import com.campusconnect.dto.request.StudentUpdateRequest;
import com.campusconnect.dto.response.StudentResponse;
import com.campusconnect.exception.BadRequestException;
import com.campusconnect.exception.NotFoundException;
import com.campusconnect.model.Student;
import com.campusconnect.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Student Service - Handles student profile operations.
 * 
 * All operations are tenant-scoped (collegeId).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentService {
    
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Transactional
    public StudentResponse registerStudent(StudentRegistrationRequest request, String collegeId) {
        if (studentRepository.existsByEmailAndCollegeId(request.getEmail(), collegeId)) {
            throw new BadRequestException("Email already registered in this college");
        }
        
        Student student = Student.builder()
            .fullName(request.getFullName())
            .email(request.getEmail())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .mobileNumber(request.getMobileNumber())
            .tenthPercentage(request.getTenthPercentage())
            .twelfthPercentage(request.getTwelfthPercentage())
            .currentCgpa(request.getCurrentCgpa())
            .activeBacklogs(request.getActiveBacklogs() != null ? request.getActiveBacklogs() : 0)
            .historyBacklogs(request.getHistoryBacklogs() != null ? request.getHistoryBacklogs() : 0)
            .branch(request.getBranch())
            .collegeId(collegeId)
            .isVerified(false)
            .verificationStatus(Student.VerificationStatus.PENDING_VERIFICATION)
            .build();
        
        student = studentRepository.save(student);
        log.info("Student registered: {} in college: {}", student.getEmail(), collegeId);
        
        return mapToResponse(student);
    }
    
    public StudentResponse getStudent(Long studentId, String collegeId) {
        Student student = studentRepository.findByIdAndCollegeId(studentId, collegeId)
            .orElseThrow(() -> new NotFoundException("Student not found"));
        
        return mapToResponse(student);
    }
    
    public StudentResponse getStudentByEmail(String email, String collegeId) {
        Student student = studentRepository.findByEmailAndCollegeId(email, collegeId)
            .orElseThrow(() -> new NotFoundException("Student not found"));
        
        return mapToResponse(student);
    }
    
    @Transactional
    public StudentResponse updateStudent(Long studentId, StudentUpdateRequest request, String collegeId) {
        Student student = studentRepository.findByIdAndCollegeId(studentId, collegeId)
            .orElseThrow(() -> new NotFoundException("Student not found"));
        
        boolean requiresReverification = false;
        
        if (request.getFullName() != null) {
            student.setFullName(request.getFullName());
        }
        if (request.getMobileNumber() != null) {
            student.setMobileNumber(request.getMobileNumber());
        }
        if (request.getBranch() != null) {
            student.setBranch(request.getBranch());
        }
        
        // Academic changes require re-verification
        if (request.getTenthPercentage() != null && !request.getTenthPercentage().equals(student.getTenthPercentage())) {
            student.setTenthPercentage(request.getTenthPercentage());
            requiresReverification = true;
        }
        if (request.getTwelfthPercentage() != null && !request.getTwelfthPercentage().equals(student.getTwelfthPercentage())) {
            student.setTwelfthPercentage(request.getTwelfthPercentage());
            requiresReverification = true;
        }
        if (request.getCurrentCgpa() != null && !request.getCurrentCgpa().equals(student.getCurrentCgpa())) {
            student.setCurrentCgpa(request.getCurrentCgpa());
            requiresReverification = true;
        }
        if (request.getActiveBacklogs() != null) {
            student.setActiveBacklogs(request.getActiveBacklogs());
            requiresReverification = true;
        }
        if (request.getHistoryBacklogs() != null) {
            student.setHistoryBacklogs(request.getHistoryBacklogs());
        }
        
        // Reset verification if academic data changed
        if (requiresReverification) {
            student.setIsVerified(false);
            student.setVerificationStatus(Student.VerificationStatus.PENDING_VERIFICATION);
            student.setVerificationNotes(null);
            log.info("Student {} requires re-verification due to academic data change", studentId);
        }
        
        student = studentRepository.save(student);
        return mapToResponse(student);
    }
    
    public Page<StudentResponse> getPendingVerifications(String collegeId, Pageable pageable) {
        return studentRepository
            .findByCollegeIdAndVerificationStatus(collegeId, Student.VerificationStatus.PENDING_VERIFICATION, pageable)
            .map(this::mapToResponse);
    }
    
    public Page<StudentResponse> getPendingVerificationsByBranch(String collegeId, String branch, Pageable pageable) {
        return studentRepository
            .findByCollegeIdAndBranchAndVerificationStatus(collegeId, branch, Student.VerificationStatus.PENDING_VERIFICATION, pageable)
            .map(this::mapToResponse);
    }
    
    /**
     * Verify student profile - Moderator workflow as per PRD
     */
    @Transactional
    public StudentResponse verifyStudent(Long studentId, Long moderatorId, boolean approved, String notes, String collegeId) {
        Student student = studentRepository.findByIdAndCollegeId(studentId, collegeId)
            .orElseThrow(() -> new NotFoundException("Student not found"));
        
        student.setIsVerified(approved);
        student.setVerificationStatus(approved 
            ? Student.VerificationStatus.VERIFIED 
            : Student.VerificationStatus.REJECTED);
        student.setVerificationNotes(notes);
        student.setVerifiedBy(moderatorId);
        student.setVerifiedAt(LocalDateTime.now());
        
        student = studentRepository.save(student);
        log.info("Student {} verification: {} by moderator {}", studentId, approved ? "APPROVED" : "REJECTED", moderatorId);
        
        return mapToResponse(student);
    }
    
    @Transactional
    public StudentResponse updateResumeUrl(Long studentId, String resumeUrl, String collegeId) {
        Student student = studentRepository.findByIdAndCollegeId(studentId, collegeId)
            .orElseThrow(() -> new NotFoundException("Student not found"));
        
        student.setResumeUrl(resumeUrl);
        student = studentRepository.save(student);
        
        return mapToResponse(student);
    }
    
    /**
     * Search students by query (name, email, roll number)
     */
    public Page<StudentResponse> searchStudents(String collegeId, String query, Pageable pageable) {
        if (query == null || query.trim().isEmpty()) {
            return studentRepository.findByCollegeId(collegeId, pageable).map(this::mapToResponse);
        }
        return studentRepository.searchByCollegeId(collegeId, query.trim(), pageable).map(this::mapToResponse);
    }
    
    private StudentResponse mapToResponse(Student student) {
        return StudentResponse.builder()
            .id(student.getId())
            .fullName(student.getFullName())
            .email(student.getEmail())
            .mobileNumber(student.getMobileNumber())
            .tenthPercentage(student.getTenthPercentage())
            .twelfthPercentage(student.getTwelfthPercentage())
            .currentCgpa(student.getCurrentCgpa())
            .activeBacklogs(student.getActiveBacklogs())
            .historyBacklogs(student.getHistoryBacklogs())
            .branch(student.getBranch())
            .resumeUrl(student.getResumeUrl())
            .profilePhotoUrl(student.getProfilePhotoUrl())
            .isVerified(student.getIsVerified())
            .verificationStatus(student.getVerificationStatus().name())
            .verificationNotes(student.getVerificationNotes())
            .isPlaced(student.getIsPlaced())
            .collegeId(student.getCollegeId())
            .createdAt(student.getCreatedAt())
            .build();
    }
}
