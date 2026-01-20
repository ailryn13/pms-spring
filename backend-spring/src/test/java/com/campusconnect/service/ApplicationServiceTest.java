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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ApplicationService - One-Click Apply flow.
 * 
 * Tests PRD Section 4, Module A requirements:
 * 1. Verification check (CRITICAL)
 * 2. Eligibility criteria validation
 * 3. Application creation
 */
@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

        @Mock
        private ApplicationRepository applicationRepository;

        @Mock
        private StudentRepository studentRepository;

        @Mock
        private JobDriveRepository jobDriveRepository;

        @Mock
        private ATSService atsService;

        @InjectMocks
        private ApplicationService applicationService;

        private Student verifiedStudent;
        private Student unverifiedStudent;
        private Student placedStudent;
        private JobDrive openJob;
        private JobDrive closedJob;

        private static final String COLLEGE_ID = "test-college";
        private static final Long STUDENT_ID = 1L;
        private static final Long JOB_ID = 1L;

        @BeforeEach
        void setUp() {
                // Verified student meeting all criteria
                verifiedStudent = Student.builder()
                                .id(STUDENT_ID)
                                .fullName("John Doe")
                                .email("john@test.com")
                                .isVerified(true)
                                .isPlaced(false)
                                .currentCgpa(new BigDecimal("8.5"))
                                .tenthPercentage(new BigDecimal("85.0"))
                                .twelfthPercentage(new BigDecimal("82.0"))
                                .activeBacklogs(0)
                                .branch("CSE")
                                .resumeUrl("https://example.com/resume.pdf") // Added for ATS test
                                .collegeId(COLLEGE_ID)
                                .build();

                // Unverified student - should fail PRD verification check
                unverifiedStudent = Student.builder()
                                .id(2L)
                                .fullName("Jane Doe")
                                .email("jane@test.com")
                                .isVerified(false)
                                .isPlaced(false)
                                .currentCgpa(new BigDecimal("9.0"))
                                .tenthPercentage(new BigDecimal("90.0"))
                                .twelfthPercentage(new BigDecimal("88.0"))
                                .activeBacklogs(0)
                                .branch("CSE")
                                .collegeId(COLLEGE_ID)
                                .build();

                // Already placed student
                placedStudent = Student.builder()
                                .id(3L)
                                .fullName("Bob Smith")
                                .email("bob@test.com")
                                .isVerified(true)
                                .isPlaced(true)
                                .currentCgpa(new BigDecimal("8.0"))
                                .collegeId(COLLEGE_ID)
                                .build();

                // Open job with standard criteria
                openJob = JobDrive.builder()
                                .id(JOB_ID)
                                .companyName("TechCorp")
                                .jobTitle("Software Engineer")
                                .jobDescription("Looking for Java and Spring developers") // Added for ATS test
                                .status(JobDrive.JobStatus.OPEN)
                                .criteriaCgpa(new BigDecimal("7.0"))
                                .criteria10th(new BigDecimal("60.0"))
                                .criteria12th(new BigDecimal("60.0"))
                                .maxActiveBacklogs(0)
                                .eligibleBranches("CSE,IT,ECE")
                                .collegeId(COLLEGE_ID)
                                .build();

                // Closed job
                closedJob = JobDrive.builder()
                                .id(2L)
                                .companyName("ClosedCorp")
                                .jobTitle("Backend Developer")
                                .status(JobDrive.JobStatus.CLOSED)
                                .collegeId(COLLEGE_ID)
                                .build();
        }

        @Nested
        @DisplayName("PRD Verification Check (CRITICAL)")
        class VerificationCheckTests {

                @Test
                @DisplayName("Should reject unverified student as per PRD Senior Mentor Note")
                void shouldRejectUnverifiedStudent() {
                        // Given: Student is not verified by moderator
                        when(studentRepository.findByIdAndCollegeId(2L, COLLEGE_ID))
                                        .thenReturn(Optional.of(unverifiedStudent));
                        when(jobDriveRepository.findByIdAndCollegeId(JOB_ID, COLLEGE_ID))
                                        .thenReturn(Optional.of(openJob));

                        // When/Then: Application should be rejected
                        assertThatThrownBy(() -> applicationService.applyForJob(2L, JOB_ID, new ApplyJobRequest(),
                                        COLLEGE_ID))
                                        .isInstanceOf(BadRequestException.class)
                                        .hasMessageContaining("Profile not verified");

                        // Verify no application was created
                        verify(applicationRepository, never()).save(any());
                }

                @Test
                @DisplayName("Should accept verified student")
                void shouldAcceptVerifiedStudent() {
                        // Given: Student is verified
                        when(studentRepository.findByIdAndCollegeId(STUDENT_ID, COLLEGE_ID))
                                        .thenReturn(Optional.of(verifiedStudent));
                        when(jobDriveRepository.findByIdAndCollegeId(JOB_ID, COLLEGE_ID))
                                        .thenReturn(Optional.of(openJob));
                        when(applicationRepository.existsByStudentIdAndJobDriveIdAndCollegeId(STUDENT_ID, JOB_ID,
                                        COLLEGE_ID))
                                        .thenReturn(false);
                        when(atsService.calculateATSScore(any(), any()))
                                        .thenReturn(new ATSService.ATSResult(75, java.util.List.of("Java", "Spring")));
                        when(applicationRepository.save(any(Application.class)))
                                        .thenAnswer(inv -> {
                                                Application app = inv.getArgument(0);
                                                app.setId(1L);
                                                return app;
                                        });

                        // When
                        ApplicationResponse response = applicationService.applyForJob(
                                        STUDENT_ID, JOB_ID, new ApplyJobRequest(), COLLEGE_ID);

                        // Then
                        assertThat(response).isNotNull();
                        verify(applicationRepository).save(any(Application.class));
                }
        }

        @Nested
        @DisplayName("PRD Eligibility Criteria")
        class EligibilityCriteriaTests {

                @Test
                @DisplayName("Should reject student with low CGPA")
                void shouldRejectLowCgpa() {
                        // Given: Student with CGPA below criteria
                        Student lowCgpaStudent = Student.builder()
                                        .id(4L)
                                        .fullName("Low CGPA")
                                        .isVerified(true)
                                        .isPlaced(false)
                                        .currentCgpa(new BigDecimal("5.5")) // Below 7.0
                                        .tenthPercentage(new BigDecimal("85.0"))
                                        .twelfthPercentage(new BigDecimal("82.0"))
                                        .activeBacklogs(0)
                                        .branch("CSE")
                                        .collegeId(COLLEGE_ID)
                                        .build();

                        when(studentRepository.findByIdAndCollegeId(4L, COLLEGE_ID))
                                        .thenReturn(Optional.of(lowCgpaStudent));
                        when(jobDriveRepository.findByIdAndCollegeId(JOB_ID, COLLEGE_ID))
                                        .thenReturn(Optional.of(openJob));
                        when(applicationRepository.existsByStudentIdAndJobDriveIdAndCollegeId(4L, JOB_ID, COLLEGE_ID))
                                        .thenReturn(false);

                        // When/Then
                        assertThatThrownBy(() -> applicationService.applyForJob(4L, JOB_ID, new ApplyJobRequest(),
                                        COLLEGE_ID))
                                        .isInstanceOf(BadRequestException.class)
                                        .hasMessageContaining("CGPA requirement not met");
                }

                @Test
                @DisplayName("Should reject student with too many backlogs")
                void shouldRejectTooManyBacklogs() {
                        // Given: Student with active backlogs
                        Student backlogStudent = Student.builder()
                                        .id(5L)
                                        .fullName("Has Backlogs")
                                        .isVerified(true)
                                        .isPlaced(false)
                                        .currentCgpa(new BigDecimal("8.0"))
                                        .tenthPercentage(new BigDecimal("85.0"))
                                        .twelfthPercentage(new BigDecimal("82.0"))
                                        .activeBacklogs(2) // More than 0 allowed
                                        .branch("CSE")
                                        .collegeId(COLLEGE_ID)
                                        .build();

                        when(studentRepository.findByIdAndCollegeId(5L, COLLEGE_ID))
                                        .thenReturn(Optional.of(backlogStudent));
                        when(jobDriveRepository.findByIdAndCollegeId(JOB_ID, COLLEGE_ID))
                                        .thenReturn(Optional.of(openJob));
                        when(applicationRepository.existsByStudentIdAndJobDriveIdAndCollegeId(5L, JOB_ID, COLLEGE_ID))
                                        .thenReturn(false);

                        // When/Then
                        assertThatThrownBy(() -> applicationService.applyForJob(5L, JOB_ID, new ApplyJobRequest(),
                                        COLLEGE_ID))
                                        .isInstanceOf(BadRequestException.class)
                                        .hasMessageContaining("Too many active backlogs");
                }

                @Test
                @DisplayName("Should reject ineligible branch")
                void shouldRejectIneligibleBranch() {
                        // Given: Student from non-eligible branch
                        Student mechStudent = Student.builder()
                                        .id(6L)
                                        .fullName("Mech Student")
                                        .isVerified(true)
                                        .isPlaced(false)
                                        .currentCgpa(new BigDecimal("9.0"))
                                        .tenthPercentage(new BigDecimal("90.0"))
                                        .twelfthPercentage(new BigDecimal("88.0"))
                                        .activeBacklogs(0)
                                        .branch("MECH") // Not in CSE,IT,ECE
                                        .collegeId(COLLEGE_ID)
                                        .build();

                        when(studentRepository.findByIdAndCollegeId(6L, COLLEGE_ID))
                                        .thenReturn(Optional.of(mechStudent));
                        when(jobDriveRepository.findByIdAndCollegeId(JOB_ID, COLLEGE_ID))
                                        .thenReturn(Optional.of(openJob));
                        when(applicationRepository.existsByStudentIdAndJobDriveIdAndCollegeId(6L, JOB_ID, COLLEGE_ID))
                                        .thenReturn(false);

                        // When/Then
                        assertThatThrownBy(() -> applicationService.applyForJob(6L, JOB_ID, new ApplyJobRequest(),
                                        COLLEGE_ID))
                                        .isInstanceOf(BadRequestException.class)
                                        .hasMessageContaining("branch")
                                        .hasMessageContaining("not eligible");
                }
        }

        @Nested
        @DisplayName("Application State Checks")
        class ApplicationStateTests {

                @Test
                @DisplayName("Should reject duplicate application")
                void shouldRejectDuplicateApplication() {
                        when(studentRepository.findByIdAndCollegeId(STUDENT_ID, COLLEGE_ID))
                                        .thenReturn(Optional.of(verifiedStudent));
                        when(jobDriveRepository.findByIdAndCollegeId(JOB_ID, COLLEGE_ID))
                                        .thenReturn(Optional.of(openJob));
                        when(applicationRepository.existsByStudentIdAndJobDriveIdAndCollegeId(STUDENT_ID, JOB_ID,
                                        COLLEGE_ID))
                                        .thenReturn(true); // Already applied

                        assertThatThrownBy(
                                        () -> applicationService.applyForJob(STUDENT_ID, JOB_ID, new ApplyJobRequest(),
                                                        COLLEGE_ID))
                                        .isInstanceOf(BadRequestException.class)
                                        .hasMessageContaining("already applied");
                }

                @Test
                @DisplayName("Should reject application to closed job")
                void shouldRejectClosedJob() {
                        when(studentRepository.findByIdAndCollegeId(STUDENT_ID, COLLEGE_ID))
                                        .thenReturn(Optional.of(verifiedStudent));
                        when(jobDriveRepository.findByIdAndCollegeId(2L, COLLEGE_ID))
                                        .thenReturn(Optional.of(closedJob));
                        when(applicationRepository.existsByStudentIdAndJobDriveIdAndCollegeId(STUDENT_ID, 2L,
                                        COLLEGE_ID))
                                        .thenReturn(false);

                        assertThatThrownBy(() -> applicationService.applyForJob(STUDENT_ID, 2L, new ApplyJobRequest(),
                                        COLLEGE_ID))
                                        .isInstanceOf(BadRequestException.class)
                                        .hasMessageContaining("no longer accepting applications");
                }

                @Test
                @DisplayName("Should reject already placed student")
                void shouldRejectPlacedStudent() {
                        when(studentRepository.findByIdAndCollegeId(3L, COLLEGE_ID))
                                        .thenReturn(Optional.of(placedStudent));
                        when(jobDriveRepository.findByIdAndCollegeId(JOB_ID, COLLEGE_ID))
                                        .thenReturn(Optional.of(openJob));
                        when(applicationRepository.existsByStudentIdAndJobDriveIdAndCollegeId(3L, JOB_ID, COLLEGE_ID))
                                        .thenReturn(false);

                        assertThatThrownBy(() -> applicationService.applyForJob(3L, JOB_ID, new ApplyJobRequest(),
                                        COLLEGE_ID))
                                        .isInstanceOf(BadRequestException.class)
                                        .hasMessageContaining("already been placed");
                }
        }

        @Nested
        @DisplayName("Not Found Scenarios")
        class NotFoundTests {

                @Test
                @DisplayName("Should throw not found for missing student")
                void shouldThrowForMissingStudent() {
                        when(studentRepository.findByIdAndCollegeId(999L, COLLEGE_ID))
                                        .thenReturn(Optional.empty());

                        assertThatThrownBy(() -> applicationService.applyForJob(999L, JOB_ID, new ApplyJobRequest(),
                                        COLLEGE_ID))
                                        .isInstanceOf(NotFoundException.class)
                                        .hasMessageContaining("Student not found");
                }

                @Test
                @DisplayName("Should throw not found for missing job")
                void shouldThrowForMissingJob() {
                        when(studentRepository.findByIdAndCollegeId(STUDENT_ID, COLLEGE_ID))
                                        .thenReturn(Optional.of(verifiedStudent));
                        when(jobDriveRepository.findByIdAndCollegeId(999L, COLLEGE_ID))
                                        .thenReturn(Optional.empty());

                        assertThatThrownBy(
                                        () -> applicationService.applyForJob(STUDENT_ID, 999L, new ApplyJobRequest(),
                                                        COLLEGE_ID))
                                        .isInstanceOf(NotFoundException.class)
                                        .hasMessageContaining("Job drive not found");
                }
        }
}
