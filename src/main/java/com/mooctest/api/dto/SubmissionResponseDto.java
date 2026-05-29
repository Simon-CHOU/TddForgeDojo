package com.mooctest.api.dto;

import com.mooctest.coach.CoachFeedback;
import com.mooctest.coach.FeedbackSeverity;
import com.mooctest.domain.model.TddState;

public class SubmissionResponseDto {
    private boolean accepted;
    private TddState newState;
    private String message;
    private FeedbackSeverity severity;
    private java.util.List<String> suggestions;

    public SubmissionResponseDto() {}

    public SubmissionResponseDto(boolean accepted, TddState newState, CoachFeedback feedback) {
        this.accepted = accepted;
        this.newState = newState;
        if (feedback != null) {
            this.message = feedback.getMessage();
            this.severity = feedback.getSeverity();
            this.suggestions = feedback.getSuggestions();
        }
    }

    public boolean isAccepted() { return accepted; }
    public void setAccepted(boolean accepted) { this.accepted = accepted; }
    public TddState getNewState() { return newState; }
    public void setNewState(TddState newState) { this.newState = newState; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public FeedbackSeverity getSeverity() { return severity; }
    public void setSeverity(FeedbackSeverity severity) { this.severity = severity; }
    public java.util.List<String> getSuggestions() { return suggestions; }
    public void setSuggestions(java.util.List<String> suggestions) { this.suggestions = suggestions; }
}
