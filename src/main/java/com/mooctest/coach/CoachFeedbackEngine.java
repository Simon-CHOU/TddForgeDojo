package com.mooctest.coach;

import com.mooctest.domain.model.InvalidStateTransitionException;
import com.mooctest.domain.model.TddState;
import com.mooctest.judge.ExecutionResult;
import com.mooctest.judge.ExecutionResultType;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class CoachFeedbackEngine {

    private static final Pattern ASSERTION_PATTERN = Pattern.compile(
        "expected:\\s*<(.+?)>\\s*but was:\\s*<(.+?)>", Pattern.CASE_INSENSITIVE);

    public CoachFeedback analyzeTestSubmission(TddState currentState, ExecutionResult result) {
        return switch (currentState) {
            case RED -> analyzeRedPhaseTest(result);
            case GREEN -> analyzeGreenPhaseTest(result);
            case REFACTOR -> analyzeRefactorPhaseTest(result);
            case COMPLETED -> new CoachFeedback(
                "This challenge is already completed. Start a new challenge to continue practicing.",
                FeedbackSeverity.GUIDANCE, currentState, List.of("Start a new challenge"));
        };
    }

    public CoachFeedback analyzeStateViolation(InvalidStateTransitionException exception) {
        List<String> suggestions = new ArrayList<>();
        TddState currentState = exception.getCurrentState();
        String action = exception.getAttemptedAction();

        suggestions.add(switch (currentState) {
            case RED -> "You are in the RED phase. Write a failing test first.";
            case GREEN -> "You are in the GREEN phase. Write code to make the failing test pass.";
            case REFACTOR -> "You are in the REFACTOR phase. Clean up your code while keeping tests green.";
            case COMPLETED -> "This session is complete.";
        });

        return new CoachFeedback(
            exception.getMessage(),
            FeedbackSeverity.WARNING,
            currentState,
            suggestions
        );
    }

    private CoachFeedback analyzeRedPhaseTest(ExecutionResult result) {
        if (result.getType() == ExecutionResultType.COMPILE_ERROR) {
            List<String> suggestions = List.of(
                "Check class and method names match your test framework",
                "Make sure you're importing JUnit 5 assertions",
                "Fix one compilation error at a time"
            );
            return new CoachFeedback(
                "Compilation error in RED phase. Your test should compile (but fail). Fix the compilation errors first.",
                FeedbackSeverity.GUIDANCE, TddState.RED, suggestions);
        }

        if (result.getType() == ExecutionResultType.TEST_FAILED) {
            List<String> suggestions = List.of(
                "Write the simplest production code to make this test pass",
                "Don't write more code than needed — just enough to pass",
                "Once tests pass, you'll enter the GREEN phase"
            );
            return new CoachFeedback(
                "Good! Your test fails as expected. This confirms the test is meaningful. Now move to GREEN phase.",
                FeedbackSeverity.POSITIVE, TddState.RED, suggestions);
        }

        // TEST_PASSED in RED — the user skipped RED
        List<String> suggestions = List.of(
            "Write a test that exercises NEW behavior, not existing behavior",
            "The test should fail because the feature doesn't exist yet",
            "Are you testing the right thing? The test should be for unimplemented functionality"
        );
        return new CoachFeedback(
            "Your test is passing in the RED phase — are you skipping RED? " +
            "In TDD, you must write a FAILING test before writing production code. " +
            "Write a test for behavior that doesn't exist yet.",
            FeedbackSeverity.WARNING, TddState.RED, suggestions);
    }

    private CoachFeedback analyzeGreenPhaseTest(ExecutionResult result) {
        if (result.getType() == ExecutionResultType.TEST_FAILED) {
            String hint = extractAssertionHint(result);
            List<String> suggestions = new ArrayList<>();
            suggestions.add("Focus on making the EXISTING test pass, not writing new tests");
            suggestions.add("Write the minimum code needed — no more, no less");
            if (hint != null) {
                suggestions.add("Hint: " + hint);
            }

            return new CoachFeedback(
                "Tests are still failing. Keep writing production code until all tests pass.",
                FeedbackSeverity.GUIDANCE, TddState.GREEN, suggestions);
        }

        if (result.getType() == ExecutionResultType.COMPILE_ERROR) {
            return new CoachFeedback(
                "Your production code has compilation errors. Fix them to make the tests pass.",
                FeedbackSeverity.GUIDANCE, TddState.GREEN,
                List.of("Check your syntax", "Make sure all referenced classes exist"));
        }

        // TEST_PASSED
        return new CoachFeedback(
            "All tests pass! Time to refactor. Clean up your code while keeping the tests green.",
            FeedbackSeverity.POSITIVE, TddState.GREEN,
            List.of("Remove duplication", "Improve variable names", "Extract methods for clarity"));
    }

    private CoachFeedback analyzeRefactorPhaseTest(ExecutionResult result) {
        if (result.getType() == ExecutionResultType.TEST_FAILED
            || result.getType() == ExecutionResultType.COMPILE_ERROR) {
            List<String> suggestions = List.of(
                "Revert your last change and try a smaller refactoring step",
                "Run tests after each small change",
                "Are you changing behavior or just structure? Refactoring should not change behavior"
            );
            return new CoachFeedback(
                "Your refactoring broke the tests! Refactoring should improve code structure " +
                "WITHOUT changing behavior. Revert and try smaller steps.",
                FeedbackSeverity.ERROR, TddState.REFACTOR, suggestions);
        }

        return new CoachFeedback(
            "Refactoring successful! Your code is cleaner and tests still pass. " +
            "This story is complete — the discipline of RED-GREEN-REFACTOR pays off.",
            FeedbackSeverity.POSITIVE, TddState.REFACTOR,
            List.of("Review what you learned from this cycle", "Move on to the next user story"));
    }

    private String extractAssertionHint(ExecutionResult result) {
        for (String diagnostic : result.getDiagnostics()) {
            var matcher = ASSERTION_PATTERN.matcher(diagnostic);
            if (matcher.find()) {
                return String.format("Expected '%s' but got '%s' — check your return value",
                    matcher.group(1), matcher.group(2));
            }
        }
        return null;
    }
}
