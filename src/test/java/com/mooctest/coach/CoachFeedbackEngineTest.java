package com.mooctest.coach;

import com.mooctest.domain.model.InvalidStateTransitionException;
import com.mooctest.domain.model.TddState;
import com.mooctest.judge.ExecutionResult;
import com.mooctest.judge.ExecutionResultType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CoachFeedbackEngineTest {

    private final CoachFeedbackEngine coach = new CoachFeedbackEngine();

    @Nested
    @DisplayName("RED Phase Feedback")
    class RedPhaseFeedback {

        @Test
        @DisplayName("Should give positive feedback when test fails in RED")
        void shouldGivePositiveFeedbackForFailingTest() {
            ExecutionResult result = new ExecutionResult(
                ExecutionResultType.TEST_FAILED,
                List.of("expected: <5> but was: <0>"),
                100
            );

            CoachFeedback feedback = coach.analyzeTestSubmission(TddState.RED, result);

            assertEquals(FeedbackSeverity.POSITIVE, feedback.getSeverity());
            assertEquals(TddState.RED, feedback.getCurrentState());
            assertTrue(feedback.getMessage().contains("fails as expected"));
            assertFalse(feedback.getSuggestions().isEmpty());
        }

        @Test
        @DisplayName("Should warn when test passes in RED phase")
        void shouldWarnWhenTestPassesInRed() {
            ExecutionResult result = new ExecutionResult(
                ExecutionResultType.TEST_PASSED,
                List.of("All tests passed."),
                100
            );

            CoachFeedback feedback = coach.analyzeTestSubmission(TddState.RED, result);

            assertEquals(FeedbackSeverity.WARNING, feedback.getSeverity());
            assertTrue(feedback.getMessage().contains("skipping RED"));
        }

        @Test
        @DisplayName("Should give guidance for compilation errors in RED")
        void shouldGiveGuidanceForCompileErrorInRed() {
            ExecutionResult result = new ExecutionResult(
                ExecutionResultType.COMPILE_ERROR,
                List.of("cannot find symbol: class Calculator"),
                50
            );

            CoachFeedback feedback = coach.analyzeTestSubmission(TddState.RED, result);

            assertEquals(FeedbackSeverity.GUIDANCE, feedback.getSeverity());
            assertTrue(feedback.getMessage().contains("compilation errors"));
        }
    }

    @Nested
    @DisplayName("GREEN Phase Feedback")
    class GreenPhaseFeedback {

        @Test
        @DisplayName("Should guide when tests still fail in GREEN")
        void shouldGuideWhenTestsStillFail() {
            ExecutionResult result = new ExecutionResult(
                ExecutionResultType.TEST_FAILED,
                List.of("expected: <5> but was: <3>"),
                100
            );

            CoachFeedback feedback = coach.analyzeTestSubmission(TddState.GREEN, result);

            assertEquals(FeedbackSeverity.GUIDANCE, feedback.getSeverity());
            assertTrue(feedback.getMessage().contains("still failing"));
        }

        @Test
        @DisplayName("Should give positive feedback when tests pass in GREEN")
        void shouldGivePositiveFeedbackForPassingTests() {
            ExecutionResult result = new ExecutionResult(
                ExecutionResultType.TEST_PASSED,
                List.of("All tests passed."),
                150
            );

            CoachFeedback feedback = coach.analyzeTestSubmission(TddState.GREEN, result);

            assertEquals(FeedbackSeverity.POSITIVE, feedback.getSeverity());
            assertTrue(feedback.getMessage().contains("refactor"));
        }
    }

    @Nested
    @DisplayName("REFACTOR Phase Feedback")
    class RefactorPhaseFeedback {

        @Test
        @DisplayName("Should give error when refactoring breaks tests")
        void shouldErrorWhenRefactoringBreaksTests() {
            ExecutionResult result = new ExecutionResult(
                ExecutionResultType.TEST_FAILED,
                List.of("NullPointerException"),
                80
            );

            CoachFeedback feedback = coach.analyzeTestSubmission(TddState.REFACTOR, result);

            assertEquals(FeedbackSeverity.ERROR, feedback.getSeverity());
            assertTrue(feedback.getMessage().contains("broke the tests"));
            assertTrue(feedback.getSuggestions().stream().anyMatch(
                s -> s.contains("Revert")));
        }

        @Test
        @DisplayName("Should give positive feedback when refactoring succeeds")
        void shouldGivePositiveFeedbackForSuccessfulRefactoring() {
            ExecutionResult result = new ExecutionResult(
                ExecutionResultType.TEST_PASSED,
                List.of("All tests passed after refactoring."),
                120
            );

            CoachFeedback feedback = coach.analyzeTestSubmission(TddState.REFACTOR, result);

            assertEquals(FeedbackSeverity.POSITIVE, feedback.getSeverity());
            assertTrue(feedback.getMessage().contains("successful"));
        }
    }

    @Nested
    @DisplayName("State Violation Feedback")
    class StateViolationFeedback {

        @Test
        @DisplayName("Should analyze state violation exceptions")
        void shouldAnalyzeStateViolations() {
            InvalidStateTransitionException ex = new InvalidStateTransitionException(
                TddState.RED, "submitCode", "Expected state GREEN but was RED.");

            CoachFeedback feedback = coach.analyzeStateViolation(ex);

            assertEquals(FeedbackSeverity.WARNING, feedback.getSeverity());
            assertEquals(TddState.RED, feedback.getCurrentState());
            assertTrue(feedback.getMessage().contains("submitCode"));
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Should handle COMPLETED state")
        void shouldHandleCompletedState() {
            ExecutionResult result = new ExecutionResult(
                ExecutionResultType.TEST_PASSED, List.of(), 100);

            CoachFeedback feedback = coach.analyzeTestSubmission(TddState.COMPLETED, result);

            assertEquals(FeedbackSeverity.GUIDANCE, feedback.getSeverity());
            assertTrue(feedback.getMessage().contains("already completed"));
        }

        @Test
        @DisplayName("Should extract assertion hints from diagnostics")
        void shouldExtractAssertionHints() {
            ExecutionResult result = new ExecutionResult(
                ExecutionResultType.TEST_FAILED,
                List.of("expected: <5> but was: <3>"),
                100
            );

            CoachFeedback feedback = coach.analyzeTestSubmission(TddState.GREEN, result);
            boolean hasHint = feedback.getSuggestions().stream()
                .anyMatch(s -> s.contains("Expected '5' but got '3'"));
            assertTrue(hasHint);
        }
    }
}
