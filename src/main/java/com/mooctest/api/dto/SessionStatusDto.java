package com.mooctest.api.dto;

import com.mooctest.domain.model.TddState;
import com.mooctest.domain.model.TddSession;
import com.mooctest.domain.service.TddTrainingService;

import java.util.List;

public class SessionStatusDto {
    private String sessionId;
    private TddState currentState;
    private String currentStoryTitle;
    private String currentStoryDescription;
    private int storyIndex;
    private int totalStories;
    private List<TddSession.StateTransition> transitionLog;
    private boolean completed;

    public SessionStatusDto() {}

    public SessionStatusDto(TddTrainingService.SessionStatus status) {
        this.sessionId = status.sessionId();
        this.currentState = status.currentState();
        this.currentStoryTitle = status.currentStoryTitle();
        this.currentStoryDescription = status.currentStoryDescription();
        this.storyIndex = status.storyIndex();
        this.totalStories = status.totalStories();
        this.transitionLog = status.transitionLog();
        this.completed = status.completed();
    }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public TddState getCurrentState() { return currentState; }
    public void setCurrentState(TddState currentState) { this.currentState = currentState; }
    public String getCurrentStoryTitle() { return currentStoryTitle; }
    public void setCurrentStoryTitle(String currentStoryTitle) { this.currentStoryTitle = currentStoryTitle; }
    public String getCurrentStoryDescription() { return currentStoryDescription; }
    public void setCurrentStoryDescription(String currentStoryDescription) { this.currentStoryDescription = currentStoryDescription; }
    public int getStoryIndex() { return storyIndex; }
    public void setStoryIndex(int storyIndex) { this.storyIndex = storyIndex; }
    public int getTotalStories() { return totalStories; }
    public void setTotalStories(int totalStories) { this.totalStories = totalStories; }
    public List<TddSession.StateTransition> getTransitionLog() { return transitionLog; }
    public void setTransitionLog(List<TddSession.StateTransition> transitionLog) { this.transitionLog = transitionLog; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
