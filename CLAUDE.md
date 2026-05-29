# CLAUDE.md - TDD Agile Coach Platform

## 1. Ralph Loop Core Principle
Operate strictly within the Ralph Loop (Think -> Tool -> Confirm -> Iterate):
*   **Think**: Analyze the TDD State Machine rules before altering domain logic.
*   **Tool**: Run test suites continuously (`./mvnw test`) to verify state transitions.
*   **Confirm**: Ensure every micro-step respects the "Red-Green-Refactor" invariant.

---

## 2. Platform Core Architecture (Clean DDD)
*   **Domain Model**: Driven by TDD State Machine. 
    *   `Session`: Tracks a programmer's current training session.
    *   `Challenge`: Contains a series of progressive `UserStory` steps.
    *   `TddState`: Enum `[RED, GREEN, REFACTOR, COMPLETED]`.
*   **Judge Engine**: Executes code, parses JUnit test reports, and categorizes results into `[COMPILE_ERROR, TEST_FAILED, TEST_PASSED]`.
*   **Coach Agent**: Evaluates the *behavior* of the programmer, not just the output. Generates actionable feedback based on state transition failures.

---

## 3. Strict Engineering & Guardrails
*   **Behavior Over Metrics**: Do not focus on mutation testing or absolute coverage line numbers. Focus on **state enforcement** (e.g., denying production code submittal when the session is in the `RED` state).
*   **Secure Execution**: Sandbox user submissions to prevent system abuse (`System.exit`, file I/O). Max execution time per run is 1.5 seconds to ensure low-latency feedback.
*   **No Placeholders**: Maintain 100% production-ready code with no mock implementations or pending `// TODO`s.

---

## 4. Incremental Roadmap for Claude Code

### Phase 1: TDD State Machine & Domain Engine
- [ ] **Step 1.1**: Implement `TddSession` aggregate root that handles transitions: `submitTest()` moves `RED -> GREEN` only if test fails on old code. `submitCode()` moves `GREEN -> REFACTOR` only if test passes.
- [ ] **Step 1.2**: Write unit tests for `TddSession` ensuring out-of-order submissions are strictly rejected with helpful custom exception messages.

### Phase 2: Lightweight Sandbox Judge
- [ ] **Step 2.1**: Implement `LocalJavaCompilerAndRunner` using `javax.tools.JavaCompiler` or an isolated ephemeral process to run JUnit 5 tests.
- [ ] **Step 2.2**: Add diagnostic parser to extract which assertion failed and why, returning clear feedback to the Coach layer.

### Phase 3: The Coach Feedback Layer (The 24/7 Trainer)
- [ ] **Step 3.1**: Create `CoachFeedbackEngine` that analyzes the compilation/test output and maps it to actionable agile advice (e.g., "You are modifying production code but your test is passing—are you skipped the RED phase?").

### Phase 4: API & Interactive UI Stub
- [ ] **Step 4.1**: Build Spring Boot REST Controllers to support a frontend terminal or wizard style interface showing: `[Current Story] -> [Your Stage: RED] -> [Editor]`.

---

## 5. Execution Shortcuts
*   **Compile & Verify**: `./mvnw clean compile`
*   **Run Coach Domain Tests**: `./mvnw test`

## 6. Current Focus
1. Generate the initial Maven/Java 21 project layout.
2. Implement and test the `TddSession` domain state machine logic (Phase 1, Step 1.1).
3. Stop and request user confirmation before proceeding to the compiler/runner integration.