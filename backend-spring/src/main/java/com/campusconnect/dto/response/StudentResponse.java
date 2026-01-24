package com.campusconnect.dto.response;

import com.campusconnect.model.Student;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Student Response DTO.
 */
@Data
@Builder
public class StudentResponse {

    private Long id;
    private String fullName;
    private String email;
    private String mobileNumber;
    private BigDecimal tenthPercentage;
    private BigDecimal twelfthPercentage;
    private BigDecimal currentCgpa;
    private Integer activeBacklogs;
    private Integer historyBacklogs;
    private String branch;
    private String department; // Alias for branch to support frontend filtering
    private String resumeUrl;
    private String profilePhotoUrl;
    private Boolean isVerified;
    private String verificationStatus;
    private String verificationNotes;
    private Boolean isPlaced;
    private String collegeId;
    private LocalDateTime createdAt;

    /**
     * Create a StudentResponse from a Student entity.
     */
    public static StudentResponse fromEntity(Student student) {
        if (student == null) {
            return null;
        }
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
                .department(student.getBranch())
                .resumeUrl(student.getResumeUrl())
                .profilePhotoUrl(student.getProfilePhotoUrl())
                .isVerified(student.getIsVerified())
                .verificationStatus(
                        student.getVerificationStatus() != null ? student.getVerificationStatus().name() : null)
                .verificationNotes(student.getVerificationNotes())
                .isPlaced(student.getIsPlaced())
                .collegeId(student.getCollegeId())
                .createdAt(student.getCreatedAt())
                .build();
    }
}
