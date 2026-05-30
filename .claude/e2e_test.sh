#!/usr/bin/env bash
# E2E TDD Cycle Verification Script
# Automates the full RED->GREEN->REFACTOR->COMPLETED cycle via curl
# No external dependencies (no jq required)

set -e
BASE="http://localhost:8981/api/tdd"
PASS=0
FAIL=0

check() {
  local label="$1" expected="$2" actual="$3"
  if echo "$actual" | grep -q "$expected"; then
    echo "  [PASS] $label"
    PASS=$((PASS+1))
  else
    echo "  [FAIL] $label — expected: $expected"
    echo "    response: $actual"
    FAIL=$((FAIL+1))
  fi
}

# Extract JSON string value: grep for "key":"value" and extract value
jsonval() {
  local key="$1" text="$2"
  echo "$text" | grep -o "\"$key\":\"[^\"]*\"" | head -1 | sed 's/.*:"//;s/"//'
}

echo "=== E2E: Full TDD Cycle ==="
echo ""

# 1. List challenges
echo "1. List challenges"
RESP=$(curl -s "$BASE/challenges")
check "challenges endpoint returns id" '"id"' "$RESP"
echo "  response: $RESP"
echo ""

# 2. Start session (JSON body, not query param)
echo "2. Start session"
RESP=$(curl -s -X POST "$BASE/sessions" \
  -H "Content-Type: application/json" \
  -d '{"challengeId":"fizzbuzz"}')
SESSION_ID=$(echo "$RESP" | grep -o '"sessionId":"[^"]*"' | head -1 | sed 's/"sessionId":"//;s/"//')
check "session created" '"sessionId"' "$RESP"
check "state is RED" '"RED"' "$RESP"
echo "  Session ID: $SESSION_ID"
echo "  response: $RESP"
echo ""

if [ -z "$SESSION_ID" ]; then
  echo "FATAL: Could not create session. Aborting."
  exit 1
fi

# 3. Submit failing test (RED phase — test must FAIL)
echo "3. Submit failing test (RED -> GREEN)"
# Code that throws, so test will fail
RESP=$(curl -s -X POST "$BASE/sessions/$SESSION_ID/submit-test" \
  -H "Content-Type: application/json" \
  -d '{"code":"public class FizzBuzz { public String fizzBuzz(int n) { throw new UnsupportedOperationException(\"not implemented\"); } }"}')
check "test accepted" '"accepted":true' "$RESP"
check "transitioned to GREEN" '"GREEN"' "$RESP"
check "positive feedback" '"POSITIVE"' "$RESP"
echo "  response: $RESP"
echo ""

# 4. Submit correct code (GREEN phase — test must PASS)
echo "4. Submit correct code (GREEN -> REFACTOR)"
RESP=$(curl -s -X POST "$BASE/sessions/$SESSION_ID/submit-code" \
  -H "Content-Type: application/json" \
  -d '{"code":"public class FizzBuzz { public String fizzBuzz(int n) { return String.valueOf(n); } }"}')
check "code accepted" '"accepted":true' "$RESP"
check "transitioned to REFACTOR" '"REFACTOR"' "$RESP"
check "positive feedback" '"POSITIVE"' "$RESP"
echo "  response: $RESP"
echo ""

# 5. Submit refactor (REFACTOR phase — test must still PASS)
echo "5. Submit refactor (REFACTOR -> RED for story 2)"
RESP=$(curl -s -X POST "$BASE/sessions/$SESSION_ID/submit-refactor" \
  -H "Content-Type: application/json" \
  -d '{"code":"public class FizzBuzz { public String fizzBuzz(int n) { return Integer.toString(n); } }"}')
check "refactor accepted" '"accepted":true' "$RESP"
# After refactor, story 2 begins -> RED
echo "  response: $RESP"
echo ""

# 6. Check session status after story 1 completion
echo "6. Verify session status (should be RED for story 2)"
RESP=$(curl -s "$BASE/sessions/$SESSION_ID")
check "state is RED for story 2" '"RED"' "$RESP"
check "story index is 1" '"storyIndex":1' "$RESP"
echo "  response: $RESP"
echo ""

# 7. Story 2: Submit failing test (RED -> GREEN)
echo "7. Story 2: Submit failing test (RED -> GREEN)"
RESP=$(curl -s -X POST "$BASE/sessions/$SESSION_ID/submit-test" \
  -H "Content-Type: application/json" \
  -d '{"code":"public class FizzBuzz { public String fizzBuzz(int n) { return String.valueOf(n); } }"}')
check "story2 test accepted" '"accepted":true' "$RESP"
check "story2 state GREEN" '"GREEN"' "$RESP"
echo "  response: $RESP"
echo ""

# 8. Story 2: Submit correct code (GREEN -> REFACTOR)
echo "8. Story 2: Submit correct code (GREEN -> REFACTOR)"
RESP=$(curl -s -X POST "$BASE/sessions/$SESSION_ID/submit-code" \
  -H "Content-Type: application/json" \
  -d '{"code":"public class FizzBuzz { public String fizzBuzz(int n) { if (n % 3 == 0) return \"Fizz\"; return String.valueOf(n); } }"}')
check "story2 code accepted" '"accepted":true' "$RESP"
check "story2 state REFACTOR" '"REFACTOR"' "$RESP"
echo "  response: $RESP"
echo ""

# 9. Story 2: Submit refactor (REFACTOR -> COMPLETED)
echo "9. Story 2: Submit refactor (REFACTOR -> COMPLETED)"
RESP=$(curl -s -X POST "$BASE/sessions/$SESSION_ID/submit-refactor" \
  -H "Content-Type: application/json" \
  -d '{"code":"public class FizzBuzz { public String fizzBuzz(int n) { if (n % 3 == 0) return \"Fizz\"; return Integer.toString(n); } }"}')
check "challenge completed" '"COMPLETED"' "$RESP"
echo "  response: $RESP"
echo ""

# 10. Verify rejection on completed session
echo "10. Reject submission on COMPLETED"
RESP=$(curl -s -X POST "$BASE/sessions/$SESSION_ID/submit-test" \
  -H "Content-Type: application/json" \
  -d '{"code":"public class FizzBuzz { public String fizzBuzz(int n) { return \"done\"; } }"}')
check "rejected on COMPLETED" '"accepted":false' "$RESP"
echo "  response: $RESP"
echo ""

# 11. Final session status
echo "11. Final session status"
RESP=$(curl -s "$BASE/sessions/$SESSION_ID")
check "session completed flag" '"completed":true' "$RESP"
check "state is COMPLETED" '"COMPLETED"' "$RESP"
echo "  response: $RESP"
echo ""

# 12. State enforcement: submit code in RED should be rejected
echo "12. State enforcement: start new session, try wrong action"
RESP=$(curl -s -X POST "$BASE/sessions" \
  -H "Content-Type: application/json" \
  -d '{"challengeId":"fizzbuzz"}')
SID2=$(echo "$RESP" | grep -o '"sessionId":"[^"]*"' | head -1 | sed 's/"sessionId":"//;s/"//')
# Submit code in RED (wrong — should be submit-test)
RESP=$(curl -s -X POST "$BASE/sessions/$SID2/submit-code" \
  -H "Content-Type: application/json" \
  -d '{"code":"public class FizzBuzz { public String fizzBuzz(int n) { return \"1\"; } }"}')
check "code in RED rejected" '"accepted":false' "$RESP"
echo "  response: $RESP"
echo ""

echo "========================================="
echo "=== E2E Results: $PASS passed, $FAIL failed ==="
if [ "$FAIL" -eq 0 ]; then
  echo "=== ALL E2E TESTS PASSED ==="
  exit 0
else
  echo "=== SOME E2E TESTS FAILED ==="
  exit 1
fi
