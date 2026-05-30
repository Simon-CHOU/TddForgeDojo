# CLAUDE.md — Agent Constitution

## 0. Definition of Done

**Code generation alone is NOT completion.**

A task is complete only when **runtime behavior is verified** with evidence. The invariant is:

```
code-emitted ≠ done
compile-passed ≠ done
tests-passed ≠ done
runtime-validated = done
```

---

## 1. Engineering Principles (Non-Negotiable)

1. **Behavior over metrics.** Focus on state enforcement, not coverage percentages.
2. **Runtime grounding.** Every change must be verified against a live running system.
3. **Iterative, not single-shot.** Implement → run → inspect → fix → rerun → validate.
4. **Adversarial self-review.** Assume your own code has bugs until proven otherwise at runtime.
5. **Evidence before assertions.** Never claim success without verification artifacts.
6. **Secure by default.** All user code execution is sandboxed. Max 1.5s per run.

---

## 2. Mandatory Verification Loop

For every implementation task, execute this loop until stable:

```
1. Start all services         (backend :8981, frontend :3000)
2. Ensure services are healthy (curl health checks)
3. Run unit + integration tests (mvn test)
4. Verify backend API manually  (curl E2E flow)
5. Verify frontend proxy        (curl :3000/api → :8981)
6. Inspect browser console      (via Playwright or manual)
7. Inspect failed requests      (network tab / server logs)
8. Fix discovered issues
9. Re-run full validation
10. Commit only after all gates pass
```

**Never stop after the first failure.** Continue iterative debugging until stable.

---

## 3. Runtime Validation Rules

Always verify at runtime:

| Concern                    | How                                            |
| -------------------------- | ---------------------------------------------- |
| Backend API correctness    | curl each endpoint, check status codes + body  |
| State machine transitions  | Walk full RED → GREEN → REFACTOR → COMPLETED   |
| Error handling             | Submit invalid state transitions, check rejections |
| Frontend-backend wire-up   | Vite proxy forwards `/api` to backend `:8981`  |
| Coach feedback             | Verify message + severity match the scenario   |
| Sandbox timeout            | Submit infinite loop, verify 1.5s cutoff       |
| Concurrent sessions        | Multiple sessions don't interfere              |
| Persistence (in-memory)    | Sessions survive between requests              |

---

## 4. Required Evidence Before Completion

Every completed task must produce:

1. **Test output** — `mvn test` passing (all suites)
2. **E2E trace** — curl log showing full TDD cycle
3. **API verification** — each endpoint returns expected shape
4. **Bug log** — issues found during verification + fixes applied
5. **State diagram** — confirmed transitions match spec

---

## 5. Forbidden Behavior

Never:

- Assume code works without execution
- Skip E2E validation
- Ignore compilation warnings
- Claim "done" based only on compilation or unit tests
- Fabricate verification results
- Skip the verification loop for "trivial" changes
- Merge without runtime evidence

---

## 6. Preferred Workflow

```
implement → compile → unit-test → start-services → e2e-curl → inspect → fix → rerun → commit
```

Not:

```
implement → compile → commit
```

---

## 7. Platform Architecture (Clean DDD)

```
api/          REST controllers (TddController)
api/dto/      Request/Response DTOs
domain/model/ Aggregate root (TddSession), entities (Challenge, UserStory), value objects (TddState)
domain/service/ Application service (TddTrainingService) — orchestrates domain + judge + coach
judge/        Sandboxed compiler (InMemoryJavaCompiler) + test runner (SandboxTestRunner)
coach/        Feedback engine (CoachFeedbackEngine) — state-aware TDD guidance
```

**Domain State Machine:**

```
RED ──(submitTest: test FAILS)──→ GREEN
GREEN ──(submitCode: test PASSES)──→ REFACTOR
REFACTOR ──(submitRefactor: test PASSES)──→ COMPLETED (or RED for next story)
```

Invalid transitions → `InvalidStateTransitionException` → 400-level rejection.

---

## 8. Technology Stack

| Layer    | Tech                                           |
| -------- | ---------------------------------------------- |
| Backend  | Java 21, Spring Boot 3.3, Maven                |
| Testing  | JUnit 5, JaCoCo, Spring Boot Test              |
| Frontend | React 19, TypeScript, Vite                     |
| Judge    | javax.tools.JavaCompiler, JUnit Platform Launcher |
| Sandbox  | Isolated thread, 1500ms timeout, daemon executor |

---

## 9. Deterministic Commands

```bash
# Backend
mvn -q compile          # Compile
mvn test                # Run all tests + JaCoCo
mvn spring-boot:run     # Start on :8981

# Frontend
cd frontend && npm run dev    # Start on :3000
cd frontend && npm run build  # Production build
cd frontend && npx tsc --noEmit  # Type-check

# E2E
bash /tmp/e2e_test.sh   # Full curl-based E2E

# Coverage
mvn test jacoco:report  # Report at target/site/jacoco/index.html
```

---

## 10. Self-Correction Protocol

When verification fails:

1. **Read the error** — don't guess
2. **Inspect server logs** — check for stack traces
3. **Isolate** — narrow to the specific failing component
4. **Fix the root cause** — not the symptom
5. **Re-verify the full loop** — not just the fixed step
6. **Document** — what broke and why

---

## 11. Current State

- [x] Phase 1: TDD State Machine & Domain Engine
- [x] Phase 2: Sandbox Judge Engine
- [x] Phase 3: Coach Feedback Engine
- [x] Phase 4: REST API + React Frontend
- [ ] E2E test suite to `specs/` as formal verification
- [ ] Playwright browser-based E2E for frontend
- [ ] More challenges beyond FizzBuzz
