package com.mooctest.domain.model;

import com.mooctest.judge.ExecutionResult;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class TddSession {
    private final String id;
    private final Challenge challenge;
    private TddState currentState;
    private final List<StateTransition> transitionLog;
    private Instant startedAt;
    private Instant completedAt;

    public TddSession(Challenge challenge) {
        this.id = UUID.randomUUID().toString();
        this.challenge = challenge;
        this.currentState = TddState.RED;
        this.transitionLog = new ArrayList<>();
        this.startedAt = Instant.now();
    }

    public String getId() { return id; }
    public Challenge getChallenge() { return challenge; }
    public TddState getCurrentState() { return currentState; }
    public List<StateTransition> getTransitionLog() { return Collections.unmodifiableList(transitionLog); }
    public Instant getStartedAt() { return startedAt; }
    public Instant getCompletedAt() { return completedAt; }

    public UserStory getCurrentStory() {
        return challenge.getCurrentStory();
    }

    public boolean isCompleted() {
        return currentState == TddState.COMPLETED && challenge.isCompleted();
    }

    public StateTransition submitTest(ExecutionResult result) {
        assertState(TddState.RED, "submit a test");

        if (!result.isFailing()) {
            throw new InvalidStateTransitionException(
                currentState, "submitTest",
                "Test must FAIL in the RED phase. Write a failing test first."
            );
        }

        TddState previousState = currentState;
        currentState = TddState.GREEN;
        StateTransition transition = new StateTransition(previousState, currentState,
            "submitTest", result.getDiagnostics());
        transitionLog.add(transition);
        return transition;
    }

    public StateTransition submitCode(ExecutionResult result) {
        assertState(TddState.GREEN, "submit production code");

        if (!result.isPassing()) {
            throw new InvalidStateTransitionException(
                currentState, "submitCode",
                "Tests must PASS in the GREEN phase. Write code that makes the tests pass."
            );
        }

        TddState previousState = currentState;
        currentState = TddState.REFACTOR;
        StateTransition transition = new StateTransition(previousState, currentState,
            "submitCode", result.getDiagnostics());
        transitionLog.add(transition);
        return transition;
    }

    public StateTransition submitRefactor(ExecutionResult result) {
        assertState(TddState.REFACTOR, "submit refactored code");

        if (!result.isPassing()) {
            throw new InvalidStateTransitionException(
                currentState, "submitRefactor",
                "Tests must still PASS after refactoring. Your refactoring broke something."
            );
        }

        TddState previousState = currentState;
        getCurrentStory().markCompleted();

        if (challenge.hasNextStory()) {
            challenge.advanceToNextStory();
            currentState = TddState.RED;
        } else {
            currentState = TddState.COMPLETED;
            completedAt = Instant.now();
        }

        StateTransition transition = new StateTransition(previousState, currentState,
            "submitRefactor", result.getDiagnostics());
        transitionLog.add(transition);
        return transition;
    }

    private void assertState(TddState expected, String action) {
        if (currentState != expected) {
            throw new InvalidStateTransitionException(
                currentState, action,
                String.format("Expected state %s but was %s.", expected, currentState)
            );
        }
    }

    public record StateTransition(
        TddState from,
        TddState to,
        String action,
        List<String> diagnostics
    ) {}
}
