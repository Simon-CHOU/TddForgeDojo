package com.mooctest.judge;

import java.util.Collections;
import java.util.List;

public class CompilationFailedException extends RuntimeException {
    private final List<String> errors;

    public CompilationFailedException(List<String> errors) {
        super("Compilation failed:\n" + String.join("\n", errors));
        this.errors = errors;
    }

    public List<String> getErrors() {
        return Collections.unmodifiableList(errors);
    }
}
