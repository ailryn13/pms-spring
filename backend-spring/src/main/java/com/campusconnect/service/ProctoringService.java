package com.campusconnect.service;

import com.campusconnect.dto.request.ProctoringWarningRequest;
import com.campusconnect.dto.response.TestAttemptResponse;
import com.campusconnect.exception.BadRequestException;
import com.campusconnect.exception.NotFoundException;
import com.campusconnect.model.TestAttempt;
import com.campusconnect.repository.TestAttemptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Proctoring Service - Assessment monitoring.
 * 
 * As per PRD Section 4, Module B: Assessment & Proctoring
 * - Tab Switch Detection
 * - Clipboard Lock monitoring
 * - Auto-disqualification logic
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProctoringService {
    
    private final TestAttemptRepository testAttemptRepository;
    
    /**
     * Start a test attempt
     */
    @Transactional
    public TestAttemptResponse startTestAttempt(Long studentId, Long testId, String collegeId) {
        if (testAttemptRepository.existsByStudentIdAndTestIdAndCollegeId(studentId, testId, collegeId)) {
            throw new BadRequestException("Test already attempted");
        }
        
        TestAttempt attempt = TestAttempt.builder()
            .testId(testId)
            .startTime(LocalDateTime.now())
            .attemptStatus(TestAttempt.AttemptStatus.IN_PROGRESS)
            .tabSwitchCount(0)
            .copyPasteAttempts(0)
            .rightClickAttempts(0)
            .fullscreenExits(0)
            .isDisqualified(false)
            .collegeId(collegeId)
            .build();
        
        // Note: Student is set separately through a ManyToOne relationship
        attempt = testAttemptRepository.save(attempt);
        log.info("Test attempt started: student={}, test={}", studentId, testId);
        
        return mapToResponse(attempt);
    }
    
    /**
     * Handle proctoring warning from frontend.
     * 
     * As per PRD: If tab_switch_count >= 3, auto-submit and flag test.
     */
    @Transactional
    public TestAttemptResponse handleWarning(Long attemptId, ProctoringWarningRequest request, String collegeId) {
        TestAttempt attempt = testAttemptRepository.findByIdAndCollegeId(attemptId, collegeId)
            .orElseThrow(() -> new NotFoundException("Test attempt not found"));
        
        if (!attempt.canContinue()) {
            throw new BadRequestException("Test already completed or disqualified");
        }
        
        switch (request.getWarningType()) {
            case TAB_SWITCH:
                attempt.recordTabSwitch();
                log.warn("Tab switch detected for attempt {}: count={}", attemptId, attempt.getTabSwitchCount());
                break;
            case COPY_PASTE:
                attempt.setCopyPasteAttempts(attempt.getCopyPasteAttempts() + 1);
                log.warn("Copy/paste attempt for attempt {}", attemptId);
                break;
            case RIGHT_CLICK:
                attempt.setRightClickAttempts(attempt.getRightClickAttempts() + 1);
                break;
            case FULLSCREEN_EXIT:
                attempt.setFullscreenExits(attempt.getFullscreenExits() + 1);
                log.warn("Fullscreen exit for attempt {}", attemptId);
                break;
        }
        
        // Auto-submit if disqualified
        if (attempt.getIsDisqualified()) {
            attempt.setSubmittedAt(LocalDateTime.now());
            attempt.setEndTime(LocalDateTime.now());
            log.info("Test attempt {} auto-submitted due to disqualification", attemptId);
        }
        
        attempt = testAttemptRepository.save(attempt);
        return mapToResponse(attempt);
    }
    
    /**
     * Submit test attempt
     */
    @Transactional
    public TestAttemptResponse submitTest(Long attemptId, Integer score, String collegeId) {
        TestAttempt attempt = testAttemptRepository.findByIdAndCollegeId(attemptId, collegeId)
            .orElseThrow(() -> new NotFoundException("Test attempt not found"));
        
        if (attempt.getAttemptStatus() != TestAttempt.AttemptStatus.IN_PROGRESS) {
            throw new BadRequestException("Test is not in progress");
        }
        
        attempt.setEndTime(LocalDateTime.now());
        attempt.setSubmittedAt(LocalDateTime.now());
        attempt.setScore(score);
        attempt.setAttemptStatus(attempt.getIsDisqualified() 
            ? TestAttempt.AttemptStatus.DISQUALIFIED 
            : TestAttempt.AttemptStatus.SUBMITTED);
        
        attempt = testAttemptRepository.save(attempt);
        log.info("Test attempt {} submitted with score {}", attemptId, score);
        
        return mapToResponse(attempt);
    }
    
    public TestAttemptResponse getAttempt(Long attemptId, String collegeId) {
        TestAttempt attempt = testAttemptRepository.findByIdAndCollegeId(attemptId, collegeId)
            .orElseThrow(() -> new NotFoundException("Test attempt not found"));
        
        return mapToResponse(attempt);
    }
    
    private TestAttemptResponse mapToResponse(TestAttempt attempt) {
        return TestAttemptResponse.builder()
            .id(attempt.getId())
            .testId(attempt.getTestId())
            .startTime(attempt.getStartTime())
            .endTime(attempt.getEndTime())
            .submittedAt(attempt.getSubmittedAt())
            .tabSwitchCount(attempt.getTabSwitchCount())
            .copyPasteAttempts(attempt.getCopyPasteAttempts())
            .rightClickAttempts(attempt.getRightClickAttempts())
            .fullscreenExits(attempt.getFullscreenExits())
            .isDisqualified(attempt.getIsDisqualified())
            .disqualificationReason(attempt.getDisqualificationReason())
            .score(attempt.getScore())
            .attemptStatus(attempt.getAttemptStatus().name())
            .canContinue(attempt.canContinue())
            .build();
    }
}
