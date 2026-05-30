# Current Task: Platform Solidification

## Completed (Iteration 1)

- [x] Maven + Spring Boot project scaffold
- [x] TDD State Machine (TddSession, TddState, Challenge, UserStory)
- [x] Sandbox Judge Engine (InMemoryJavaCompiler, SandboxTestRunner)
- [x] Coach Feedback Engine (CoachFeedbackEngine)
- [x] REST API (TddController, 6 endpoints)
- [x] React + TypeScript frontend (ChallengeList, SessionView, CodeEditor, etc.)
- [x] E2E curl verification (full cycle passes)
- [x] Bug fix: productionClassName for correct compilation
- [x] Bug fix: coach feedback uses pre-transition state
- [x] 40 tests passing, BUILD SUCCESS
- [x] Frontend-backend proxy verified

## Next Iteration

### Priority: Verification Hardening
- [ ] Add Playwright browser-based E2E tests
- [ ] Add more curl E2E scenarios (concurrent sessions, error paths)
- [ ] Run full verification loop per CLAUDE.md §2

### Priority: Additional Challenges
- [ ] String Calculator kata
- [ ] Roman Numerals kata
- [ ] Bowling Game kata

### Priority: Observability
- [ ] Add structured logging to backend
- [ ] Add request/response timing metrics

### Nice to Have
- [ ] Dark mode for frontend
- [ ] Session persistence (currently in-memory only)
- [ ] User authentication

---

## Verification Checklist (per CLAUDE.md §2)

Before claiming any task complete:

- [x] `mvn test` passes (40/40, BUILD SUCCESS)
- [x] Backend starts on :8981
- [x] Frontend starts on :3000
- [x] curl E2E passes full TDD cycle (21/21 checks)
- [x] Frontend proxy verified (:3000/api -> :8981)
- [x] State enforcement verified (code in RED rejected, COMPLETED rejection)
- [x] Bugs found during verification are fixed (E2E script: query param -> JSON body, wrong field names)
- [x] Evidence captured (test output, API responses)

## Verification Log (2026-05-30 Iteration)

| Gate | Description | Result |
|------|------------|--------|
| 1 | `mvn -q compile` | PASS |
| 2 | `mvn test` (40 tests) | PASS (0 failures) |
| 3 | Backend :8981 health | PASS |
| 4 | E2E curl (21 checks) | PASS (full RED→GREEN→REFACTOR→COMPLETED) |
| 5 | Frontend proxy :3000/api | PASS |
| 6 | Concurrent sessions | PASS (isolated state) |
| 7 | Sandbox timeout | PASS (~1500ms enforced) |
| 8 | State enforcement | PASS (out-of-order rejected) |

### Bugs Found & Fixed
- **E2E script**: Used query params for session creation (should be JSON body `{"challengeId":"fizzbuzz"}`)
- **E2E script**: Used `testCode`/`productionCode`/`refactoredCode` field names (should be `code`)
- **E2E script**: Depended on `jq` which is not available on Windows
