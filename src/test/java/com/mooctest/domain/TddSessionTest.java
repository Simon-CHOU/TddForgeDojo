package com.mooctest.domain;

import com.mooctest.domain.model.*;
import com.mooctest.judge.ExecutionResult;
import com.mooctest.judge.ExecutionResultType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TddSessionTest {

    private Challenge singleStoryChallenge;
    private Challenge multiStoryChallenge;

    @BeforeEach
    void setUp() {
        UserStory story1 = new UserStory("Calculator Addition",
            "Implement a calculator that adds two numbers",
            "assertThat(calc.add(2, 3)).isEqualTo(5);",
            "CalculatorTest", "Calculator");

        singleStoryChallenge = new Challenge("Basic Calculator", List.of(story1));

        UserStory story2 = new UserStory("Calculator Subtraction",
            "Add subtraction support",
            "assertThat(calc.subtract(5, 3)).isEqualTo(2);",
            "CalculatorTest", "Calculator");

        multiStoryChallenge = new Challenge("Advanced Calculator", List.of(story1, story2));
    }

    @Nested
    @DisplayName("Session Initialization")
    class Initialization {

        @Test
        @DisplayName("Should start in RED state")
        void shouldStartInRedState() {
            TddSession session = new TddSession(singleStoryChallenge);
            assertEquals(TddState.RED, session.getCurrentState());
        }

        @Test
        @DisplayName("Should have the correct challenge and current story")
        void shouldHaveChallengeAndCurrentStory() {
            TddSession session = new TddSession(singleStoryChallenge);
            assertNotNull(session.getChallenge());
            assertEquals("Calculator Addition", session.getCurrentStory().getTitle());
        }

        @Test
        @DisplayName("Should have empty transition log initially")
        void shouldHaveEmptyTransitionLog() {
            TddSession session = new TddSession(singleStoryChallenge);
            assertTrue(session.getTransitionLog().isEmpty());
        }

        @Test
        @DisplayName("Should record start time")
        void shouldRecordStartTime() {
            TddSession session = new TddSession(singleStoryChallenge);
            assertNotNull(session.getStartedAt());
        }
    }

    @Nested
    @DisplayName("RED Phase - submitTest")
    class RedPhase {

        @Test
        @DisplayName("Should transition RED -> GREEN when test fails")
        void shouldTransitionToGreenWhenTestFails() {
            TddSession session = new TddSession(singleStoryChallenge);
            ExecutionResult failingTest = new ExecutionResult(
                ExecutionResultType.TEST_FAILED,
                List.of("expected: <5> but was: <0>"),
                100
            );

            TddSession.StateTransition transition = session.submitTest(failingTest);

            assertEquals(TddState.GREEN, session.getCurrentState());
            assertEquals(TddState.RED, transition.from());
            assertEquals(TddState.GREEN, transition.to());
            assertEquals("submitTest", transition.action());
            assertEquals(1, session.getTransitionLog().size());
        }

        @Test
        @DisplayName("Should transition RED -> GREEN when compilation fails")
        void shouldTransitionToGreenWhenCompilationFails() {
            TddSession session = new TddSession(singleStoryChallenge);
            ExecutionResult compileError = new ExecutionResult(
                ExecutionResultType.COMPILE_ERROR,
                List.of("cannot find symbol: class Calculator"),
                50
            );

            session.submitTest(compileError);

            assertEquals(TddState.GREEN, session.getCurrentState());
        }

        @Test
        @DisplayName("Should reject test submission when test passes in RED")
        void shouldRejectWhenTestPassesInRed() {
            TddSession session = new TddSession(singleStoryChallenge);
            ExecutionResult passingTest = new ExecutionResult(
                ExecutionResultType.TEST_PASSED,
                List.of("All tests passed."),
                100
            );

            InvalidStateTransitionException ex = assertThrows(
                InvalidStateTransitionException.class,
                () -> session.submitTest(passingTest)
            );

            assertEquals(TddState.RED, ex.getCurrentState());
            assertEquals("submitTest", ex.getAttemptedAction());
            assertTrue(ex.getMessage().contains("RED phase"));
            assertEquals(TddState.RED, session.getCurrentState());
        }
    }

    @Nested
    @DisplayName("GREEN Phase - submitCode")
    class GreenPhase {

        private TddSession session;

        @BeforeEach
        void moveToGreen() {
            session = new TddSession(singleStoryChallenge);
            session.submitTest(new ExecutionResult(
                ExecutionResultType.TEST_FAILED,
                List.of("test failed as expected"),
                100
            ));
        }

        @Test
        @DisplayName("Should transition GREEN -> REFACTOR when tests pass")
        void shouldTransitionToRefactorWhenTestsPass() {
            ExecutionResult passing = new ExecutionResult(
                ExecutionResultType.TEST_PASSED,
                List.of("All tests passed."),
                150
            );

            TddSession.StateTransition transition = session.submitCode(passing);

            assertEquals(TddState.REFACTOR, session.getCurrentState());
            assertEquals(TddState.GREEN, transition.from());
            assertEquals(TddState.REFACTOR, transition.to());
        }

        @Test
        @DisplayName("Should reject code submission when tests still fail")
        void shouldRejectWhenTestsStillFail() {
            ExecutionResult stillFailing = new ExecutionResult(
                ExecutionResultType.TEST_FAILED,
                List.of("expected: <5> but was: <3>"),
                100
            );

            InvalidStateTransitionException ex = assertThrows(
                InvalidStateTransitionException.class,
                () -> session.submitCode(stillFailing)
            );

            assertEquals(TddState.GREEN, ex.getCurrentState());
            assertTrue(ex.getMessage().contains("GREEN phase"));
            assertEquals(TddState.GREEN, session.getCurrentState());
        }
    }

    @Nested
    @DisplayName("REFACTOR Phase - submitRefactor")
    class RefactorPhase {

        private TddSession session;

        @BeforeEach
        void moveToRefactor() {
            session = new TddSession(singleStoryChallenge);
            session.submitTest(new ExecutionResult(ExecutionResultType.TEST_FAILED,
                List.of("test failed"), 100));
            session.submitCode(new ExecutionResult(ExecutionResultType.TEST_PASSED,
                List.of("tests pass"), 150));
        }

        @Test
        @DisplayName("Should complete story when refactoring passes with single story")
        void shouldCompleteSessionWhenRefactoringPasses() {
            ExecutionResult passing = new ExecutionResult(
                ExecutionResultType.TEST_PASSED,
                List.of("All tests passed after refactoring."),
                120
            );

            TddSession.StateTransition transition = session.submitRefactor(passing);

            assertEquals(TddState.COMPLETED, session.getCurrentState());
            assertEquals(TddState.REFACTOR, transition.from());
            assertEquals(TddState.COMPLETED, transition.to());
            assertTrue(session.isCompleted());
            assertNotNull(session.getCompletedAt());
        }

        @Test
        @DisplayName("Should reject refactoring when tests break")
        void shouldRejectWhenTestsBreakDuringRefactoring() {
            ExecutionResult broken = new ExecutionResult(
                ExecutionResultType.TEST_FAILED,
                List.of("NullPointerException in refactored code"),
                80
            );

            InvalidStateTransitionException ex = assertThrows(
                InvalidStateTransitionException.class,
                () -> session.submitRefactor(broken)
            );

            assertTrue(ex.getMessage().contains("refactoring broke"));
            assertEquals(TddState.REFACTOR, session.getCurrentState());
        }
    }

    @Nested
    @DisplayName("State Enforcement")
    class StateEnforcement {

        @Test
        @DisplayName("Should reject submitCode in RED state")
        void shouldRejectSubmitCodeInRed() {
            TddSession session = new TddSession(singleStoryChallenge);
            ExecutionResult result = new ExecutionResult(ExecutionResultType.TEST_PASSED,
                List.of(), 100);

            InvalidStateTransitionException ex = assertThrows(
                InvalidStateTransitionException.class,
                () -> session.submitCode(result)
            );

            assertTrue(ex.getMessage().contains("Expected state GREEN"));
        }

        @Test
        @DisplayName("Should reject submitRefactor in RED state")
        void shouldRejectSubmitRefactorInRed() {
            TddSession session = new TddSession(singleStoryChallenge);
            ExecutionResult result = new ExecutionResult(ExecutionResultType.TEST_PASSED,
                List.of(), 100);

            InvalidStateTransitionException ex = assertThrows(
                InvalidStateTransitionException.class,
                () -> session.submitRefactor(result)
            );

            assertTrue(ex.getMessage().contains("Expected state REFACTOR"));
        }

        @Test
        @DisplayName("Should reject submitTest in GREEN state")
        void shouldRejectSubmitTestInGreen() {
            TddSession session = new TddSession(singleStoryChallenge);
            session.submitTest(new ExecutionResult(ExecutionResultType.TEST_FAILED,
                List.of("fail"), 100));

            ExecutionResult result = new ExecutionResult(ExecutionResultType.TEST_FAILED,
                List.of(), 100);
            InvalidStateTransitionException ex = assertThrows(
                InvalidStateTransitionException.class,
                () -> session.submitTest(result)
            );

            assertTrue(ex.getMessage().contains("Expected state RED"));
        }

        @Test
        @DisplayName("Should reject submitRefactor in GREEN state")
        void shouldRejectSubmitRefactorInGreen() {
            TddSession session = new TddSession(singleStoryChallenge);
            session.submitTest(new ExecutionResult(ExecutionResultType.TEST_FAILED,
                List.of("fail"), 100));

            ExecutionResult result = new ExecutionResult(ExecutionResultType.TEST_PASSED,
                List.of(), 100);
            InvalidStateTransitionException ex = assertThrows(
                InvalidStateTransitionException.class,
                () -> session.submitRefactor(result)
            );

            assertTrue(ex.getMessage().contains("Expected state REFACTOR"));
        }

        @Test
        @DisplayName("Should reject submitTest in REFACTOR state")
        void shouldRejectSubmitTestInRefactor() {
            TddSession session = new TddSession(singleStoryChallenge);
            session.submitTest(new ExecutionResult(ExecutionResultType.TEST_FAILED,
                List.of(), 100));
            session.submitCode(new ExecutionResult(ExecutionResultType.TEST_PASSED,
                List.of(), 100));

            ExecutionResult result = new ExecutionResult(ExecutionResultType.TEST_FAILED,
                List.of(), 100);
            InvalidStateTransitionException ex = assertThrows(
                InvalidStateTransitionException.class,
                () -> session.submitTest(result)
            );

            assertTrue(ex.getMessage().contains("Expected state RED"));
        }
    }

    @Nested
    @DisplayName("Multi-Story Challenge")
    class MultiStoryChallenge {

        @Test
        @DisplayName("Should advance to next story after completing one")
        void shouldAdvanceToNextStory() {
            TddSession session = new TddSession(multiStoryChallenge);
            assertEquals("Calculator Addition", session.getCurrentStory().getTitle());

            // Complete first story: RED -> GREEN -> REFACTOR
            session.submitTest(new ExecutionResult(ExecutionResultType.TEST_FAILED,
                List.of(), 100));
            session.submitCode(new ExecutionResult(ExecutionResultType.TEST_PASSED,
                List.of(), 100));

            TddSession.StateTransition transition = session.submitRefactor(
                new ExecutionResult(ExecutionResultType.TEST_PASSED, List.of(), 100));

            assertEquals(TddState.RED, session.getCurrentState());
            assertEquals("Calculator Subtraction", session.getCurrentStory().getTitle());
            assertEquals(TddState.REFACTOR, transition.from());
            assertEquals(TddState.RED, transition.to());
            assertFalse(session.isCompleted());
            assertEquals(3, session.getTransitionLog().size());
        }

        @Test
        @DisplayName("Should complete entire session when last story refactored")
        void shouldCompleteSessionWhenLastStoryDone() {
            TddSession session = new TddSession(multiStoryChallenge);

            // Story 1
            session.submitTest(new ExecutionResult(ExecutionResultType.TEST_FAILED,
                List.of(), 100));
            session.submitCode(new ExecutionResult(ExecutionResultType.TEST_PASSED,
                List.of(), 100));
            session.submitRefactor(new ExecutionResult(ExecutionResultType.TEST_PASSED,
                List.of(), 100));

            // Story 2
            session.submitTest(new ExecutionResult(ExecutionResultType.TEST_FAILED,
                List.of(), 100));
            session.submitCode(new ExecutionResult(ExecutionResultType.TEST_PASSED,
                List.of(), 100));
            session.submitRefactor(new ExecutionResult(ExecutionResultType.TEST_PASSED,
                List.of(), 100));

            assertEquals(TddState.COMPLETED, session.getCurrentState());
            assertTrue(session.isCompleted());
            assertEquals(6, session.getTransitionLog().size());
        }
    }

    @Nested
    @DisplayName("Full TDD Cycle")
    class FullTddCycle {

        @Test
        @DisplayName("Should trace complete RED -> GREEN -> REFACTOR -> COMPLETED")
        void shouldTraceCompleteTddCycle() {
            TddSession session = new TddSession(singleStoryChallenge);

            assertEquals(TddState.RED, session.getCurrentState());

            session.submitTest(new ExecutionResult(ExecutionResultType.TEST_FAILED,
                List.of("expected: <5> but was: <0>"), 100));
            assertEquals(TddState.GREEN, session.getCurrentState());

            session.submitCode(new ExecutionResult(ExecutionResultType.TEST_PASSED,
                List.of("All tests passed."), 150));
            assertEquals(TddState.REFACTOR, session.getCurrentState());

            session.submitRefactor(new ExecutionResult(ExecutionResultType.TEST_PASSED,
                List.of("All tests passed after cleanup."), 120));
            assertEquals(TddState.COMPLETED, session.getCurrentState());

            assertEquals(3, session.getTransitionLog().size());

            TddSession.StateTransition t1 = session.getTransitionLog().get(0);
            assertEquals(TddState.RED, t1.from());
            assertEquals(TddState.GREEN, t1.to());

            TddSession.StateTransition t2 = session.getTransitionLog().get(1);
            assertEquals(TddState.GREEN, t2.from());
            assertEquals(TddState.REFACTOR, t2.to());

            TddSession.StateTransition t3 = session.getTransitionLog().get(2);
            assertEquals(TddState.REFACTOR, t3.from());
            assertEquals(TddState.COMPLETED, t3.to());
        }
    }
}
