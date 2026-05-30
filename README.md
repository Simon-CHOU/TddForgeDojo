# TDD Agile Coach Platform

A platform that coaches developers through the Test-Driven Development discipline using a state-machine-enforced **RED → GREEN → REFACTOR** cycle.

## How It Works

```
1. Select a challenge (e.g. FizzBuzz kata)
2. Start session → enters RED state
3. Write a failing test → advances to GREEN
4. Write production code that passes → advances to REFACTOR
5. Refactor while keeping tests green → story complete, next story begins
```

The state machine enforces the TDD discipline: you can't skip RED, you can't write code before a failing test, and you can't refactor until tests pass.

## Architecture

```
Frontend (React 19 + TypeScript)     Backend (Spring Boot 3.3)
         :3000                              :8981
    ┌──────────────┐                  ┌──────────────────┐
    │  SessionView │                  │  TddController   │
    │  CodeEditor  │───/api proxy───▶│  TddTrainingSvc  │
    │  Feedback    │                  │  ┌─────────────┐ │
    │  StateBadge  │                  │  │ TddSession  │ │ ← state machine
    └──────────────┘                  │  │ Challenge   │ │
                                      │  │ UserStory   │ │
                                      │  └─────────────┘ │
                                      │  Judge Engine    │ │ ← sandboxed
                                      │  Coach Engine    │ │ ← feedback
                                      └──────────────────┘
```

**Domain model:** aggregate root `TddSession` enforces valid transitions. `CoachFeedbackEngine` provides per-state, per-result guidance. `LocalJavaCompilerAndRunner` compiles and runs user code in-memory with a 1500ms timeout.

## Quick Start

```bash
# Backend (Java 21, Maven)
mvn spring-boot:run         # starts on :8981

# Frontend (Node 22)
cd frontend && npm install && npm run dev   # starts on :3000
```

Open `http://localhost:3000`, select FizzBuzz, and follow the TDD cycle.

## API

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/tdd/challenges` | List available challenges |
| POST | `/api/tdd/sessions` | Start a training session |
| GET | `/api/tdd/sessions/{id}` | Get session status |
| POST | `/api/tdd/sessions/{id}/submit-test` | Submit test code (RED phase) |
| POST | `/api/tdd/sessions/{id}/submit-code` | Submit production code (GREEN phase) |
| POST | `/api/tdd/sessions/{id}/submit-refactor` | Submit refactored code (REFACTOR phase) |

## Commands

```bash
mvn -q compile          # Compile
mvn test                # Run 40 tests + JaCoCo coverage
mvn spring-boot:run     # Start backend on :8981
cd frontend && npm run dev    # Start frontend on :3000
cd frontend && npm run build  # Production build
cd frontend && npx tsc --noEmit  # Type-check
bash .claude/e2e_test.sh   # Full E2E verification
```

## Tech Stack

| Layer | Tech |
|-------|------|
| Backend | Java 21, Spring Boot 3.3, Maven |
| Testing | JUnit 5, JaCoCo 0.8.12, Spring Boot Test |
| Frontend | React 19, TypeScript 6, Vite 8 |
| Judge | javax.tools.JavaCompiler, JUnit Platform Launcher |
| Sandbox | Isolated daemon thread, 1500ms timeout |

## Project Structure

```
├── src/main/java/com/mooctest/
│   ├── api/            REST controllers + DTOs
│   ├── domain/model/   TddSession, Challenge, UserStory, TddState
│   ├── domain/service/ TddTrainingService (application orchestrator)
│   ├── judge/          InMemoryJavaCompiler + SandboxTestRunner
│   └── coach/          CoachFeedbackEngine
├── src/test/java/      40 tests (unit + integration)
├── frontend/           React + TypeScript SPA
├── specs/              Product specification
└── .claude/            Agent harness (skills, agents, E2E script)
```
