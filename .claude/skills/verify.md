---
name: verify
description: Execute the verification protocol from CLAUDE.md §2 — compile, test, E2E, proxy check, state machine walkthrough
---

# Verification Protocol Skill

When invoked, execute the mandatory verification loop from CLAUDE.md §2.

## Steps

### Gate 1: Compile
```bash
cd D:/ml/cc-playground/mooctest && mvn -q compile
```
FAIL → stop and fix compilation errors.

### Gate 2: Unit + Integration Tests
```bash
cd D:/ml/cc-playground/mooctest && mvn test
```
FAIL → read test output, diagnose, fix, re-run from Gate 1.

### Gate 3: Start Services
```bash
# Kill stale java processes on :8981
PID=$(netstat -ano 2>/dev/null | grep ':8981' | grep LISTENING | awk '{print $NF}' | head -1)
[ -n "$PID" ] && taskkill //F //PID $PID 2>&1

# Start backend
mvn -q spring-boot:run &
sleep 12

# Verify
curl -s http://localhost:8981/api/tdd/challenges
```

### Gate 4: E2E API Walkthrough
Run the full TDD cycle via curl:
1. Start session → expect RED
2. Submit failing stub → expect GREEN, POSITIVE feedback
3. Submit correct code → expect REFACTOR, POSITIVE feedback
4. Submit refactor → expect RED (story 2) or COMPLETED
5. If multi-story, complete story 2 → expect COMPLETED
6. Submit on COMPLETED → expect rejection

### Gate 5: Frontend Proxy
```bash
cd frontend && npm run dev &
sleep 5
curl -s http://localhost:3000/api/tdd/challenges
```
FAIL → check Vite proxy config.

### Gate 6: Report
Summarize all gates. If any failed, diagnose and fix. Do not claim success until all gates pass.

## Anti-Patterns

- Do NOT skip E2E because "the unit tests pass"
- Do NOT skip the proxy check because "the API works directly"
- Do NOT skip state enforcement checks
- Do NOT claim completion without running all gates
