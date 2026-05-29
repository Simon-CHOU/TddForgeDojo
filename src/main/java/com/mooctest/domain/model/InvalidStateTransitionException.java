package com.mooctest.domain.model;

public class InvalidStateTransitionException extends RuntimeException {
    private final TddState currentState;
    private final String attemptedAction;

    public InvalidStateTransitionException(TddState currentState, String attemptedAction, String reason) {
        super(String.format("Cannot %s while in %s state: %s", attemptedAction, currentState, reason));
        this.currentState = currentState;
        this.attemptedAction = attemptedAction;
    }

    public TddState getCurrentState() {
        return currentState;
    }

    public String getAttemptedAction() {
        return attemptedAction;
    }
}
