package com.campusconnect.service;

import com.campusconnect.dto.response.StudentResponse;
import com.campusconnect.exception.NotFoundException;
import com.campusconnect.model.Student;
import com.campusconnect.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for StudentService - Verification workflow.
 * 
 * Tests PRD Section 4, Module A requirements:
 * 1. Profile verification by Moderator
 * 2. Verification status transitions
 * 3. Verification notes tracking
 */
@ExtendWith(MockitoExtension.class)
class StudentVerificationTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private StudentService studentService;

    private static final String COLLEGE_ID = "test-college";
    private static final Long STUDENT_ID = 1L;
    private static final Long MODERATOR_ID = 100L;

    private Student pendingStudent;

    @BeforeEach
    void setUp() {
        pendingStudent = Student.builder()
                .id(STUDENT_ID)
                .fullName("Test Student")
                .email("student@test.com")
                .mobileNumber("9876543210")
                .isVerified(false)
                .verificationStatus(Student.VerificationStatus.PENDING_VERIFICATION)
                .currentCgpa(new BigDecimal("8.5"))
                .tenthPercentage(new BigDecimal("85.0"))
                .twelfthPercentage(new BigDecimal("82.0"))
                .activeBacklogs(0)
                .historyBacklogs(0)
                .branch("CSE")
                .collegeId(COLLEGE_ID)
                .build();
    }

    @Nested
    @DisplayName("PRD Moderator Verification Workflow")
    class VerificationWorkflowTests {

        @Test
        @DisplayName("Should approve student profile (isVerified = true)")
        void shouldApproveStudentProfile() {
            // Given: A student pending verification
            when(studentRepository.findByIdAndCollegeId(STUDENT_ID, COLLEGE_ID))
                    .thenReturn(Optional.of(pendingStudent));
            when(studentRepository.save(any(Student.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            // When: Moderator approves
            StudentResponse response = studentService.verifyStudent(
                    STUDENT_ID, MODERATOR_ID, true, "Documents verified", COLLEGE_ID);

            // Then: Student should be verified as per PRD
            assertThat(response.getIsVerified()).isTrue();
            assertThat(response.getVerificationStatus()).isEqualTo("VERIFIED");

            // Verify the saved student
            ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
            verify(studentRepository).save(captor.capture());
            Student saved = captor.getValue();

            assertThat(saved.getIsVerified()).isTrue();
            assertThat(saved.getVerificationStatus()).isEqualTo(Student.VerificationStatus.VERIFIED);
            assertThat(saved.getVerifiedBy()).isEqualTo(MODERATOR_ID);
            assertThat(saved.getVerifiedAt()).isNotNull();
            assertThat(saved.getVerificationNotes()).isEqualTo("Documents verified");
        }

        @Test
        @DisplayName("Should reject student profile (isVerified = false)")
        void shouldRejectStudentProfile() {
            // Given
            when(studentRepository.findByIdAndCollegeId(STUDENT_ID, COLLEGE_ID))
                    .thenReturn(Optional.of(pendingStudent));
            when(studentRepository.save(any(Student.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            // When: Moderator rejects
            StudentResponse response = studentService.verifyStudent(
                    STUDENT_ID, MODERATOR_ID, false, "10th marksheet missing", COLLEGE_ID);

            // Then: Student should remain unverified with rejection notes
            assertThat(response.getIsVerified()).isFalse();
            assertThat(response.getVerificationStatus()).isEqualTo("REJECTED");

            ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
            verify(studentRepository).save(captor.capture());
            Student saved = captor.getValue();

            assertThat(saved.getIsVerified()).isFalse();
            assertThat(saved.getVerificationStatus()).isEqualTo(Student.VerificationStatus.REJECTED);
            assertThat(saved.getVerificationNotes()).isEqualTo("10th marksheet missing");
        }

        @Test
        @DisplayName("Should record moderator ID and timestamp on verification")
        void shouldRecordModeratorIdAndTimestamp() {
            when(studentRepository.findByIdAndCollegeId(STUDENT_ID, COLLEGE_ID))
                    .thenReturn(Optional.of(pendingStudent));
            when(studentRepository.save(any(Student.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            LocalDateTime beforeVerification = LocalDateTime.now();

            studentService.verifyStudent(STUDENT_ID, MODERATOR_ID, true, null, COLLEGE_ID);

            ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
            verify(studentRepository).save(captor.capture());
            Student saved = captor.getValue();

            assertThat(saved.getVerifiedBy()).isEqualTo(MODERATOR_ID);
            assertThat(saved.getVerifiedAt()).isNotNull();
            assertThat(saved.getVerifiedAt()).isAfterOrEqualTo(beforeVerification);
        }
    }

    @Nested
    @DisplayName("Verification Edge Cases")
    class VerificationEdgeCaseTests {

        @Test
        @DisplayName("Should throw not found for missing student")
        void shouldThrowNotFoundForMissingStudent() {
            when(studentRepository.findByIdAndCollegeId(999L, COLLEGE_ID))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> studentService.verifyStudent(999L, MODERATOR_ID, true, null, COLLEGE_ID))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("not found");
        }

        @Test
        @DisplayName("Should allow approval without notes")
        void shouldAllowApprovalWithoutNotes() {
            when(studentRepository.findByIdAndCollegeId(STUDENT_ID, COLLEGE_ID))
                    .thenReturn(Optional.of(pendingStudent));
            when(studentRepository.save(any(Student.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            StudentResponse response = studentService.verifyStudent(
                    STUDENT_ID, MODERATOR_ID, true, null, COLLEGE_ID);

            assertThat(response.getIsVerified()).isTrue();
        }

        @Test
        @DisplayName("Should handle empty notes string")
        void shouldHandleEmptyNotesString() {
            when(studentRepository.findByIdAndCollegeId(STUDENT_ID, COLLEGE_ID))
                    .thenReturn(Optional.of(pendingStudent));
            when(studentRepository.save(any(Student.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            StudentResponse response = studentService.verifyStudent(
                    STUDENT_ID, MODERATOR_ID, true, "", COLLEGE_ID);

            assertThat(response.getIsVerified()).isTrue();
        }
    }

    @Nested
    @DisplayName("Multi-Tenancy Enforcement")
    class MultiTenancyTests {

        @Test
        @DisplayName("Should not find student from different college")
        void shouldNotFindStudentFromDifferentCollege() {
            // Given: Student belongs to COLLEGE_ID
            when(studentRepository.findByIdAndCollegeId(STUDENT_ID, "other-college"))
                    .thenReturn(Optional.empty());

            // When/Then: Should not find when using different college
            assertThatThrownBy(
                    () -> studentService.verifyStudent(STUDENT_ID, MODERATOR_ID, true, null, "other-college"))
                    .isInstanceOf(NotFoundException.class);
        }
    }
}
