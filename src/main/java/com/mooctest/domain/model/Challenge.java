package com.mooctest.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Challenge {
    private final String id;
    private final String title;
    private final List<UserStory> stories;
    private int currentStoryIndex;

    public Challenge(String title, List<UserStory> stories) {
        if (stories == null || stories.isEmpty()) {
            throw new IllegalArgumentException("Challenge must have at least one user story");
        }
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.stories = new ArrayList<>(stories);
        this.currentStoryIndex = 0;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }

    public UserStory getCurrentStory() {
        return stories.get(currentStoryIndex);
    }

    public List<UserStory> getStories() {
        return Collections.unmodifiableList(stories);
    }

    public int getCurrentStoryIndex() { return currentStoryIndex; }

    public boolean hasNextStory() {
        return currentStoryIndex < stories.size() - 1;
    }

    public UserStory advanceToNextStory() {
        if (!hasNextStory()) {
            throw new IllegalStateException("No more stories in this challenge");
        }
        stories.get(currentStoryIndex).markCompleted();
        currentStoryIndex++;
        return getCurrentStory();
    }

    public boolean isCompleted() {
        return !hasNextStory() && getCurrentStory().isCompleted();
    }
}
