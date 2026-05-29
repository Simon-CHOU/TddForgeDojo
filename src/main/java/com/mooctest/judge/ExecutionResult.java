package com.mooctest.judge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExecutionResult {
    private final ExecutionResultType type;
    private final List<String> diagnostics;
    private final long executionTimeMs;

    public ExecutionResult(ExecutionResultType type, List<String> diagnostics, long executionTimeMs) {
        this.type = type;
        this.diagnostics = diagnostics != null ? new ArrayList<>(diagnostics) : new ArrayList<>();
        this.executionTimeMs = executionTimeMs;
    }

    public ExecutionResultType getType() { return type; }
    public List<String> getDiagnostics() { return Collections.unmodifiableList(diagnostics); }
    public long getExecutionTimeMs() { return executionTimeMs; }

    public boolean isFailing() {
        return type == ExecutionResultType.COMPILE_ERROR || type == ExecutionResultType.TEST_FAILED;
    }

    public boolean isPassing() {
        return type == ExecutionResultType.TEST_PASSED;
    }
}
