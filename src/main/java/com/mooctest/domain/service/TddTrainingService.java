package com.mooctest.domain.service;

import com.mooctest.coach.CoachFeedback;
import com.mooctest.coach.CoachFeedbackEngine;
import com.mooctest.domain.model.*;
import com.mooctest.judge.ExecutionResult;
import com.mooctest.judge.ExecutionResultType;
import com.mooctest.judge.LocalJavaCompilerAndRunner;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TddTrainingService {

    private final Map<String, TddSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, Challenge> challenges = new ConcurrentHashMap<>();
    private final LocalJavaCompilerAndRunner judge;
    private final CoachFeedbackEngine coach;

    public TddTrainingService() {
        this.judge = new LocalJavaCompilerAndRunner();
        this.coach = new CoachFeedbackEngine();
        initializeDefaultChallenges();
    }

    private void initializeDefaultChallenges() {
        Challenge fizzbuzz = createFizzBuzzChallenge();
        challenges.put(fizzbuzz.getId(), fizzbuzz);
    }

    private Challenge createFizzBuzzChallenge() {
        UserStory story1 = new UserStory(
            "Return number as string for non-multiples",
            "For numbers not divisible by 3 or 5, return the number as a string.",
            """
            import org.junit.jupiter.api.Test;
            import static org.junit.jupiter.api.Assertions.*;
            public class FizzBuzzTest {
                @Test void shouldReturnNumberAsString() {
                    FizzBuzz fb = new FizzBuzz();
                    assertEquals("1", fb.fizzBuzz(1));
                    assertEquals("2", fb.fizzBuzz(2));
                }
            }
            """,
            "FizzBuzzTest", "FizzBuzz"
        );

        UserStory story2 = new UserStory(
            "Return Fizz for multiples of 3",
            "For numbers divisible by 3, return \"Fizz\".",
            """
            import org.junit.jupiter.api.Test;
            import static org.junit.jupiter.api.Assertions.*;
            public class FizzBuzzTest {
                @Test void shouldReturnFizzForMultiplesOf3() {
                    FizzBuzz fb = new FizzBuzz();
                    assertEquals("Fizz", fb.fizzBuzz(3));
                    assertEquals("Fizz", fb.fizzBuzz(6));
                }
            }
            """,
            "FizzBuzzTest", "FizzBuzz"
        );

        return new Challenge("FizzBuzz TDD Kata", List.of(story1, story2));
    }

    public Challenge addChallenge(String id, Challenge challenge) {
        challenges.put(id, challenge);
        return challenge;
    }

    public List<Challenge> listChallenges() {
        return List.copyOf(challenges.values());
    }

    public Challenge getChallenge(String challengeId) {
        Challenge c = challenges.get(challengeId);
        if (c == null) throw new NoSuchElementException("Challenge not found: " + challengeId);
        return c;
    }

    public TddSession startSession(String challengeId) {
        Challenge challenge = getChallenge(challengeId);
        TddSession session = new TddSession(challenge);
        sessions.put(session.getId(), session);
        return session;
    }

    public TddSession getSession(String sessionId) {
        TddSession s = sessions.get(sessionId);
        if (s == null) throw new NoSuchElementException("Session not found: " + sessionId);
        return s;
    }

    public record SubmissionResponse(
        boolean accepted,
        TddState newState,
        CoachFeedback feedback,
        TddSession.StateTransition transition
    ) {}

    public SubmissionResponse submitTest(String sessionId, String testCode) {
        TddSession session = getSession(sessionId);
        ExecutionResult result = executeCode(session, testCode);

        try {
            TddState stateBefore = session.getCurrentState();
            TddSession.StateTransition transition = session.submitTest(result);
            CoachFeedback feedback = coach.analyzeTestSubmission(stateBefore, result);
            return new SubmissionResponse(true, session.getCurrentState(), feedback, transition);
        } catch (InvalidStateTransitionException e) {
            CoachFeedback feedback = coach.analyzeStateViolation(e);
            return new SubmissionResponse(false, session.getCurrentState(), feedback, null);
        }
    }

    public SubmissionResponse submitCode(String sessionId, String productionCode) {
        TddSession session = getSession(sessionId);
        ExecutionResult result = executeCode(session, productionCode);

        try {
            TddState stateBefore = session.getCurrentState();
            TddSession.StateTransition transition = session.submitCode(result);
            CoachFeedback feedback = coach.analyzeTestSubmission(stateBefore, result);
            return new SubmissionResponse(true, session.getCurrentState(), feedback, transition);
        } catch (InvalidStateTransitionException e) {
            CoachFeedback feedback = coach.analyzeStateViolation(e);
            return new SubmissionResponse(false, session.getCurrentState(), feedback, null);
        }
    }

    public SubmissionResponse submitRefactor(String sessionId, String refactoredCode) {
        TddSession session = getSession(sessionId);
        ExecutionResult result = executeCode(session, refactoredCode);

        try {
            TddState stateBefore = session.getCurrentState();
            TddSession.StateTransition transition = session.submitRefactor(result);
            CoachFeedback feedback = coach.analyzeTestSubmission(stateBefore, result);
            return new SubmissionResponse(true, session.getCurrentState(), feedback, transition);
        } catch (InvalidStateTransitionException e) {
            CoachFeedback feedback = coach.analyzeStateViolation(e);
            return new SubmissionResponse(false, session.getCurrentState(), feedback, null);
        }
    }

    private ExecutionResult executeCode(TddSession session, String userCode) {
        UserStory story = session.getCurrentStory();
        Map<String, String> sources = new LinkedHashMap<>();
        sources.put(story.getProductionClassName(), userCode);
        sources.put(story.getTestClassName(), story.getTestCodeTemplate());

        return judge.compileAndRun(sources, Set.of(story.getTestClassName()));
    }

    public record SessionStatus(
        String sessionId,
        TddState currentState,
        String currentStoryTitle,
        String currentStoryDescription,
        String testCodeTemplate,
        String productionClassName,
        int storyIndex,
        int totalStories,
        List<TddSession.StateTransition> transitionLog,
        boolean completed
    ) {}

    public SessionStatus getSessionStatus(String sessionId) {
        TddSession session = getSession(sessionId);
        Challenge challenge = session.getChallenge();
        UserStory story = session.getCurrentStory();
        return new SessionStatus(
            session.getId(),
            session.getCurrentState(),
            story.getTitle(),
            story.getDescription(),
            story.getTestCodeTemplate(),
            story.getProductionClassName(),
            challenge.getCurrentStoryIndex(),
            challenge.getStories().size(),
            session.getTransitionLog(),
            session.isCompleted()
        );
    }
}
