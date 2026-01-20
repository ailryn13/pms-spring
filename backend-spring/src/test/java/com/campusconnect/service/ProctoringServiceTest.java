package com.campusconnect.service;

import com.campusconnect.dto.request.ProctoringWarningRequest;
import com.campusconnect.dto.response.TestAttemptResponse;
import com.campusconnect.exception.BadRequestException;
import com.campusconnect.exception.NotFoundException;
import com.campusconnect.model.TestAttempt;
import com.campusconnect.repository.TestAttemptRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProctoringService - Assessment monitoring.
 * 
 * Tests PRD Section 4, Module B requirements:
 * 1. Tab switch detection
 * 2. Copy/paste detection
 * 3. Auto-disqualification at 3 violations
 */
@ExtendWith(MockitoExtension.class)
class ProctoringServiceTest {

    @Mock
    private TestAttemptRepository testAttemptRepository;

    @InjectMocks
    private ProctoringService proctoringService;

    private static final String COLLEGE_ID = "test-college";
    private static final Long TEST_ID = 1L;
    private static final Long ATTEMPT_ID = 1L;
    private static final Long STUDENT_ID = 1L;

    private TestAttempt inProgressAttempt;
    private TestAttempt attemptWithTwoWarnings;
    private TestAttempt disqualifiedAttempt;

    @BeforeEach
    void setUp() {
        // Fresh in-progress attempt
        inProgressAttempt = TestAttempt.builder()
                .id(ATTEMPT_ID)
                .testId(TEST_ID)
                .startTime(LocalDateTime.now())
                .attemptStatus(TestAttempt.AttemptStatus.IN_PROGRESS)
                .tabSwitchCount(0)
                .copyPasteAttempts(0)
                .rightClickAttempts(0)
                .fullscreenExits(0)
                .isDisqualified(false)
                .collegeId(COLLEGE_ID)
                .build();

        // Attempt with 2 warnings - one more will disqualify
        attemptWithTwoWarnings = TestAttempt.builder()
                .id(2L)
                .testId(TEST_ID)
                .startTime(LocalDateTime.now())
                .attemptStatus(TestAttempt.AttemptStatus.IN_PROGRESS)
                .tabSwitchCount(2) // PRD: disqualify at >= 3
                .copyPasteAttempts(0)
                .rightClickAttempts(0)
                .fullscreenExits(0)
                .isDisqualified(false)
                .collegeId(COLLEGE_ID)
                .build();

        // Already disqualified attempt
        disqualifiedAttempt = TestAttempt.builder()
                .id(3L)
                .testId(TEST_ID)
                .startTime(LocalDateTime.now())
                .attemptStatus(TestAttempt.AttemptStatus.DISQUALIFIED)
                .tabSwitchCount(3)
                .isDisqualified(true)
                .disqualificationReason("Too many tab switches")
                .collegeId(COLLEGE_ID)
                .build();
    }

    @Nested
    @DisplayName("Start Test Attempt")
    class StartTestAttemptTests {

        @Test
        @DisplayName("Should start new test attempt")
        void shouldStartNewTestAttempt() {
            when(testAttemptRepository.existsByStudentIdAndTestIdAndCollegeId(STUDENT_ID, TEST_ID, COLLEGE_ID))
                    .thenReturn(false);
            when(testAttemptRepository.save(any(TestAttempt.class)))
                    .thenAnswer(inv -> {
                        TestAttempt attempt = inv.getArgument(0);
                        attempt.setId(ATTEMPT_ID);
                        return attempt;
                    });

            TestAttemptResponse response = proctoringService.startTestAttempt(STUDENT_ID, TEST_ID, COLLEGE_ID);

            assertThat(response).isNotNull();
            assertThat(response.getTabSwitchCount()).isZero();
            assertThat(response.getIsDisqualified()).isFalse();
            verify(testAttemptRepository).save(any(TestAttempt.class));
        }

        @Test
        @DisplayName("Should reject duplicate test attempt")
        void shouldRejectDuplicateTestAttempt() {
            when(testAttemptRepository.existsByStudentIdAndTestIdAndCollegeId(STUDENT_ID, TEST_ID, COLLEGE_ID))
                    .thenReturn(true);

            assertThatThrownBy(() -> proctoringService.startTestAttempt(STUDENT_ID, TEST_ID, COLLEGE_ID))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("already attempted");
        }
    }

    @Nested
    @DisplayName("PRD Tab Switch Detection")
    class TabSwitchDetectionTests {

        @Test
        @DisplayName("Should record tab switch warning")
        void shouldRecordTabSwitchWarning() {
            when(testAttemptRepository.findByIdAndCollegeId(ATTEMPT_ID, COLLEGE_ID))
                    .thenReturn(Optional.of(inProgressAttempt));
            when(testAttemptRepository.save(any(TestAttempt.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            ProctoringWarningRequest request = new ProctoringWarningRequest();
            request.setWarningType(ProctoringWarningRequest.WarningType.TAB_SWITCH);

            TestAttemptResponse response = proctoringService.handleWarning(ATTEMPT_ID, request, COLLEGE_ID);

            assertThat(response.getTabSwitchCount()).isEqualTo(1);
            assertThat(response.getIsDisqualified()).isFalse();
            assertThat(response.getCanContinue()).isTrue();
        }

        @Test
        @DisplayName("Should auto-disqualify at 3 tab switches (PRD requirement)")
        void shouldAutoDisqualifyAtThreeTabSwitches() {
            // This is the CRITICAL PRD requirement: tab_switch_count >= 3 triggers
            // disqualification
            when(testAttemptRepository.findByIdAndCollegeId(2L, COLLEGE_ID))
                    .thenReturn(Optional.of(attemptWithTwoWarnings));
            when(testAttemptRepository.save(any(TestAttempt.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            ProctoringWarningRequest request = new ProctoringWarningRequest();
            request.setWarningType(ProctoringWarningRequest.WarningType.TAB_SWITCH);

            TestAttemptResponse response = proctoringService.handleWarning(2L, request, COLLEGE_ID);

            // Verify PRD requirement: isDisqualified should be true after 3rd tab switch
            assertThat(response.getTabSwitchCount()).isEqualTo(3);
            assertThat(response.getIsDisqualified()).isTrue();
            assertThat(response.getCanContinue()).isFalse();

            // Verify auto-submit occurred
            ArgumentCaptor<TestAttempt> captor = ArgumentCaptor.forClass(TestAttempt.class);
            verify(testAttemptRepository).save(captor.capture());
            TestAttempt savedAttempt = captor.getValue();
            assertThat(savedAttempt.getSubmittedAt()).isNotNull();
            assertThat(savedAttempt.getEndTime()).isNotNull();
        }
    }

    @Nested
    @DisplayName("PRD Clipboard Lock Detection")
    class ClipboardDetectionTests {

        @Test
        @DisplayName("Should record copy/paste attempt")
        void shouldRecordCopyPasteAttempt() {
            when(testAttemptRepository.findByIdAndCollegeId(ATTEMPT_ID, COLLEGE_ID))
                    .thenReturn(Optional.of(inProgressAttempt));
            when(testAttemptRepository.save(any(TestAttempt.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            ProctoringWarningRequest request = new ProctoringWarningRequest();
            request.setWarningType(ProctoringWarningRequest.WarningType.COPY_PASTE);

            TestAttemptResponse response = proctoringService.handleWarning(ATTEMPT_ID, request, COLLEGE_ID);

            assertThat(response.getCopyPasteAttempts()).isEqualTo(1);
        }

        @Test
        @DisplayName("Should record right-click attempt")
        void shouldRecordRightClickAttempt() {
            when(testAttemptRepository.findByIdAndCollegeId(ATTEMPT_ID, COLLEGE_ID))
                    .thenReturn(Optional.of(inProgressAttempt));
            when(testAttemptRepository.save(any(TestAttempt.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            ProctoringWarningRequest request = new ProctoringWarningRequest();
            request.setWarningType(ProctoringWarningRequest.WarningType.RIGHT_CLICK);

            TestAttemptResponse response = proctoringService.handleWarning(ATTEMPT_ID, request, COLLEGE_ID);

            assertThat(response.getRightClickAttempts()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Fullscreen Exit Detection")
    class FullscreenDetectionTests {

        @Test
        @DisplayName("Should record fullscreen exit")
        void shouldRecordFullscreenExit() {
            when(testAttemptRepository.findByIdAndCollegeId(ATTEMPT_ID, COLLEGE_ID))
                    .thenReturn(Optional.of(inProgressAttempt));
            when(testAttemptRepository.save(any(TestAttempt.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            ProctoringWarningRequest request = new ProctoringWarningRequest();
            request.setWarningType(ProctoringWarningRequest.WarningType.FULLSCREEN_EXIT);

            TestAttemptResponse response = proctoringService.handleWarning(ATTEMPT_ID, request, COLLEGE_ID);

            assertThat(response.getFullscreenExits()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Warning on Completed/Disqualified Attempt")
    class CompletedAttemptTests {

        @Test
        @DisplayName("Should reject warning on disqualified attempt")
        void shouldRejectWarningOnDisqualifiedAttempt() {
            when(testAttemptRepository.findByIdAndCollegeId(3L, COLLEGE_ID))
                    .thenReturn(Optional.of(disqualifiedAttempt));

            ProctoringWarningRequest request = new ProctoringWarningRequest();
            request.setWarningType(ProctoringWarningRequest.WarningType.TAB_SWITCH);

            assertThatThrownBy(() -> proctoringService.handleWarning(3L, request, COLLEGE_ID))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("already completed or disqualified");
        }
    }

    @Nested
    @DisplayName("Submit Test")
    class SubmitTestTests {

        @Test
        @DisplayName("Should submit test with score")
        void shouldSubmitTestWithScore() {
            when(testAttemptRepository.findByIdAndCollegeId(ATTEMPT_ID, COLLEGE_ID))
                    .thenReturn(Optional.of(inProgressAttempt));
            when(testAttemptRepository.save(any(TestAttempt.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            TestAttemptResponse response = proctoringService.submitTest(ATTEMPT_ID, 85, COLLEGE_ID);

            assertThat(response.getScore()).isEqualTo(85);
            assertThat(response.getAttemptStatus()).isEqualTo("SUBMITTED");

            ArgumentCaptor<TestAttempt> captor = ArgumentCaptor.forClass(TestAttempt.class);
            verify(testAttemptRepository).save(captor.capture());
            TestAttempt saved = captor.getValue();
            assertThat(saved.getEndTime()).isNotNull();
            assertThat(saved.getSubmittedAt()).isNotNull();
        }

        @Test
        @DisplayName("Should reject submit on completed attempt")
        void shouldRejectSubmitOnCompletedAttempt() {
            TestAttempt submittedAttempt = TestAttempt.builder()
                    .id(4L)
                    .attemptStatus(TestAttempt.AttemptStatus.SUBMITTED)
                    .collegeId(COLLEGE_ID)
                    .build();

            when(testAttemptRepository.findByIdAndCollegeId(4L, COLLEGE_ID))
                    .thenReturn(Optional.of(submittedAttempt));

            assertThatThrownBy(() -> proctoringService.submitTest(4L, 90, COLLEGE_ID))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("not in progress");
        }
    }

    @Nested
    @DisplayName("Not Found Scenarios")
    class NotFoundTests {

        @Test
        @DisplayName("Should throw not found for missing attempt on warning")
        void shouldThrowNotFoundForMissingAttemptOnWarning() {
            when(testAttemptRepository.findByIdAndCollegeId(999L, COLLEGE_ID))
                    .thenReturn(Optional.empty());

            ProctoringWarningRequest request = new ProctoringWarningRequest();
            request.setWarningType(ProctoringWarningRequest.WarningType.TAB_SWITCH);

            assertThatThrownBy(() -> proctoringService.handleWarning(999L, request, COLLEGE_ID))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("Test attempt not found");
        }
    }
}
