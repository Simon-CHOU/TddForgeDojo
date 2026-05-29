package com.mooctest.coach;

import com.mooctest.domain.model.TddState;

import java.util.List;

public class CoachFeedback {
    private final String message;
    private final FeedbackSeverity severity;
    private final TddState currentState;
    private final List<String> suggestions;

    public CoachFeedback(String message, FeedbackSeverity severity,
                         TddState currentState, List<String> suggestions) {
        this.message = message;
        this.severity = severity;
        this.currentState = currentState;
        this.suggestions = suggestions != null ? List.copyOf(suggestions) : List.of();
    }

    public String getMessage() { return message; }
    public FeedbackSeverity getSeverity() { return severity; }
    public TddState getCurrentState() { return currentState; }
    public List<String> getSuggestions() { return suggestions; }
}
