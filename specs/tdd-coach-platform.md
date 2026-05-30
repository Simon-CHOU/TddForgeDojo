# Spec: TDD Agile Coach Platform

## Goal

Build a platform that coaches developers through the TDD (Test-Driven Development) discipline using a state-machine-enforced RED-GREEN-REFACTOR cycle.

---

## Core User Flow

```
1. User selects a challenge (e.g., FizzBuzz kata)
2. Session starts in RED state
3. User writes a failing test → system runs it → test must FAIL → advances to GREEN
4. User writes production code → system runs tests → tests must PASS → advances to REFACTOR
5. User refactors code → system runs tests → tests must still PASS → story complete
6. Next story begins (back to RED) or challenge completes (COMPLETED)
```

---

## Domain Model

### TddState
```
RED → GREEN → REFACTOR → COMPLETED
```

### TddSession (Aggregate Root)
- `submitTest(ExecutionResult)` — RED → GREEN (result must be failing)
- `submitCode(ExecutionResult)` — GREEN → REFACTOR (result must be passing)
- `submitRefactor(ExecutionResult)` — REFACTOR → COMPLETED (result must be passing)
- Invalid transitions throw `InvalidStateTransitionException` with actionable message

### Challenge
- Contains ordered list of UserStory objects
- Tracks current story index
- `advanceToNextStory()` marks current complete, moves to next

### UserStory
- title, description, testCodeTemplate, testClassName, productionClassName
- `markCompleted()` flags the story done

---

## Judge Engine

### Input
- Map of source files (production class + test class)
- Set of test class names to execute

### Output
- `ExecutionResult` with type: `COMPILE_ERROR | TEST_FAILED | TEST_PASSED`
- Diagnostics list with assertion failure details
- Execution time in ms

### Constraints
- Max execution: 1500ms
- Sandboxed in daemon thread
- Uses `javax.tools.JavaCompiler` (in-memory)
- Uses JUnit Platform Launcher for test discovery/execution

---

## Coach Feedback Engine

### Per-State Analysis

| State | Result | Severity | Message Theme |
|-------|--------|----------|---------------|
| RED | TEST_FAILED | POSITIVE | "Test fails as expected, move to GREEN" |
| RED | TEST_PASSED | WARNING | "Are you skipping RED? Write a failing test first" |
| RED | COMPILE_ERROR | GUIDANCE | "Fix compilation errors first" |
| GREEN | TEST_PASSED | POSITIVE | "All tests pass, time to refactor" |
| GREEN | TEST_FAILED | GUIDANCE | "Tests still failing, keep writing code" |
| REFACTOR | TEST_PASSED | POSITIVE | "Refactoring successful" |
| REFACTOR | TEST_FAILED | ERROR | "Refactoring broke tests, revert and try smaller steps" |

### State Violation
- Catches `InvalidStateTransitionException`
- Provides phase-appropriate guidance based on current state

---

## REST API

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/tdd/challenges` | List available challenges |
| POST | `/api/tdd/sessions` | Start a training session |
| GET | `/api/tdd/sessions/{id}` | Get session status |
| POST | `/api/tdd/sessions/{id}/submit-test` | Submit test (RED phase) |
| POST | `/api/tdd/sessions/{id}/submit-code` | Submit code (GREEN phase) |
| POST | `/api/tdd/sessions/{id}/submit-refactor` | Submit refactored code (REFACTOR phase) |

### Response Shapes

**SessionStatus:**
```json
{
  "sessionId": "uuid",
  "currentState": "RED",
  "currentStoryTitle": "...",
  "currentStoryDescription": "...",
  "storyIndex": 0,
  "totalStories": 2,
  "transitionLog": [{"from":"RED","to":"GREEN","action":"submitTest","diagnostics":[]}],
  "completed": false
}
```

**SubmissionResponse:**
```json
{
  "accepted": true,
  "newState": "GREEN",
  "message": "Good! Your test fails as expected...",
  "severity": "POSITIVE",
  "suggestions": ["Write the simplest production code..."]
}
```

---

## Frontend (React + TypeScript)

### Pages
1. **ChallengeList** — select a challenge to begin
2. **SessionView** — code editor, state badge, coach feedback, transition log

### Components
- `StateBadge` — colored pill for RED/GREEN/REFACTOR/COMPLETED
- `CodeEditor` — textarea + submit button, phase-aware labels
- `FeedbackPanel` — severity-colored message + suggestions
- `TransitionLog` — reverse-chronological state transitions

### Wire-up
- Vite dev server on `:3000`
- Proxy `/api` → `http://localhost:8981`

---

## Acceptance Criteria

1. [x] Full TDD cycle: RED → GREEN → REFACTOR → COMPLETED works via curl
2. [x] Multi-story challenge: story completion advances to next story
3. [x] State enforcement: out-of-order submissions rejected with clear messages
4. [x] Coach feedback: correct severity and message for each state/result combination
5. [x] Sandbox timeout: infinite loops killed at 1500ms
6. [x] Frontend proxy: `:3000/api` forwards to `:8981`
7. [x] 40 unit + integration tests passing
8. [ ] Playwright browser E2E test
9. [ ] Additional challenges (String Calculator, Roman Numerals, Bowling Game)
