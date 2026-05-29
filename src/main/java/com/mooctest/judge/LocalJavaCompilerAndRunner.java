package com.mooctest.judge;

import java.util.*;

public class LocalJavaCompilerAndRunner {

    private final InMemoryJavaCompiler compiler;
    private final SandboxTestRunner testRunner;

    public LocalJavaCompilerAndRunner() {
        this.compiler = new InMemoryJavaCompiler();
        this.testRunner = new SandboxTestRunner();
    }

    /**
     * Compile and run the provided source code.
     * The source map should contain fully-qualified class names as keys and source code as values.
     * The testClassNames set identifies which classes contain @Test methods to execute.
     */
    public ExecutionResult compileAndRun(Map<String, String> sourceFiles, Set<String> testClassNames) {
        long startTime = System.currentTimeMillis();

        if (sourceFiles == null || sourceFiles.isEmpty()) {
            return new ExecutionResult(
                ExecutionResultType.COMPILE_ERROR,
                List.of("No source files provided."),
                0
            );
        }

        if (testClassNames == null || testClassNames.isEmpty()) {
            return new ExecutionResult(
                ExecutionResultType.COMPILE_ERROR,
                List.of("No test classes specified."),
                0
            );
        }

        Map<String, byte[]> compiledClasses;
        try {
            compiledClasses = compiler.compile(sourceFiles);
        } catch (CompilationFailedException e) {
            long elapsed = System.currentTimeMillis() - startTime;
            List<String> diagnostics = new ArrayList<>();
            diagnostics.add("Compilation failed:");
            diagnostics.addAll(e.getErrors());
            return new ExecutionResult(ExecutionResultType.COMPILE_ERROR, diagnostics, elapsed);
        }

        long compileTime = System.currentTimeMillis() - startTime;

        ClassLoader classLoader = compiler.getClassLoader(
            Thread.currentThread().getContextClassLoader());

        ExecutionResult testResult = testRunner.runTests(classLoader, testClassNames);

        long totalTime = System.currentTimeMillis() - startTime;
        List<String> allDiagnostics = new ArrayList<>();
        allDiagnostics.add(String.format("Compilation: %dms, Execution: %dms",
            compileTime, totalTime - compileTime));
        allDiagnostics.addAll(testResult.getDiagnostics());

        return new ExecutionResult(testResult.getType(), allDiagnostics, totalTime);
    }

    public void clear() {
        compiler.clear();
    }
}
