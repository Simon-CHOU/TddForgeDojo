package com.mooctest.judge;

import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.TestTag;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.engine.reporting.ReportEntry;
import org.junit.platform.launcher.*;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

public class SandboxTestRunner {

    private static final long MAX_EXECUTION_MS = 1500;

    public ExecutionResult runTests(ClassLoader classLoader, Set<String> testClassNames) {
        ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "sandbox-test-runner");
            t.setDaemon(true);
            t.setContextClassLoader(classLoader);
            return t;
        });

        Future<ExecutionResult> future = executor.submit(() -> executeTests(classLoader, testClassNames));

        try {
            return future.get(MAX_EXECUTION_MS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            return new ExecutionResult(
                ExecutionResultType.TEST_FAILED,
                List.of("Execution timed out after " + MAX_EXECUTION_MS + "ms. " +
                        "Check for infinite loops or excessive computation."),
                MAX_EXECUTION_MS
            );
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            return new ExecutionResult(
                ExecutionResultType.TEST_FAILED,
                List.of("Test execution error: " + cause.getMessage()),
                0
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new ExecutionResult(
                ExecutionResultType.TEST_FAILED,
                List.of("Test execution was interrupted."),
                0
            );
        } finally {
            executor.shutdownNow();
        }
    }

    private ExecutionResult executeTests(ClassLoader classLoader, Set<String> testClassNames) {
        LauncherDiscoveryRequestBuilder requestBuilder = new LauncherDiscoveryRequestBuilder();

        for (String className : testClassNames) {
            requestBuilder.selectors(DiscoverySelectors.selectClass(className));
        }

        LauncherDiscoveryRequest request = requestBuilder.build();
        Launcher launcher = LauncherFactory.create();

        TestResultCollector collector = new TestResultCollector();
        launcher.execute(request, collector);

        return collector.toExecutionResult();
    }

    private static class TestResultCollector implements TestExecutionListener {
        private final List<String> diagnostics = Collections.synchronizedList(new ArrayList<>());
        private volatile int testsFound = 0;
        private volatile int testsPassed = 0;
        private volatile int testsFailed = 0;
        private volatile boolean hasFailure = false;

        @Override
        public void executionStarted(TestIdentifier testIdentifier) {
            if (testIdentifier.isTest()) {
                testsFound++;
            }
        }

        @Override
        public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult result) {
            if (!testIdentifier.isTest()) return;

            switch (result.getStatus()) {
                case SUCCESSFUL -> testsPassed++;
                case FAILED -> {
                    testsFailed++;
                    hasFailure = true;
                    result.getThrowable().ifPresentOrElse(
                        t -> diagnostics.add(String.format("FAIL: %s — %s: %s",
                            testIdentifier.getDisplayName(),
                            t.getClass().getSimpleName(),
                            t.getMessage() != null ? t.getMessage() : "no message")),
                        () -> diagnostics.add("FAIL: " + testIdentifier.getDisplayName())
                    );
                }
                case ABORTED -> {
                    testsFailed++;
                    hasFailure = true;
                    diagnostics.add("ABORTED: " + testIdentifier.getDisplayName());
                }
            }
        }

        @Override
        public void reportingEntryPublished(TestIdentifier testIdentifier, ReportEntry entry) {
            // Capture standard output from tests
            entry.getKeyValuePairs().forEach((k, v) -> {
                if (!diagnostics.contains(v)) {
                    diagnostics.add(v);
                }
            });
        }

        ExecutionResult toExecutionResult() {
            if (testsFound == 0) {
                return new ExecutionResult(
                    ExecutionResultType.TEST_FAILED,
                    List.of("No tests found. Make sure your test class contains @Test annotated methods."),
                    0
                );
            }

            ExecutionResultType type = hasFailure
                ? ExecutionResultType.TEST_FAILED
                : ExecutionResultType.TEST_PASSED;

            List<String> summary = new ArrayList<>();
            summary.add(String.format("Tests: %d passed, %d failed, %d total",
                testsPassed, testsFailed, testsFound));
            summary.addAll(diagnostics);

            return new ExecutionResult(type, summary, 0);
        }
    }
}
