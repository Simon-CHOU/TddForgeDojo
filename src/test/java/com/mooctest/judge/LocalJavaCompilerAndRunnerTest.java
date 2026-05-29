package com.mooctest.judge;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LocalJavaCompilerAndRunnerTest {

    private LocalJavaCompilerAndRunner judge;

    @BeforeEach
    void setUp() {
        judge = new LocalJavaCompilerAndRunner();
    }

    private static final String CALCULATOR_SOURCE = """
        public class Calculator {
            public int add(int a, int b) {
                return a + b;
            }

            public int subtract(int a, int b) {
                return a - b;
            }
        }
        """;

    private static final String PASSING_TEST_SOURCE = """
        import org.junit.jupiter.api.Test;
        import static org.junit.jupiter.api.Assertions.*;

        public class CalculatorTest {
            @Test
            void testAdd() {
                Calculator calc = new Calculator();
                assertEquals(5, calc.add(2, 3));
            }

            @Test
            void testSubtract() {
                Calculator calc = new Calculator();
                assertEquals(2, calc.subtract(5, 3));
            }
        }
        """;

    private static final String FAILING_TEST_SOURCE = """
        import org.junit.jupiter.api.Test;
        import static org.junit.jupiter.api.Assertions.*;

        public class CalculatorFailingTest {
            @Test
            void testAddFails() {
                Calculator calc = new Calculator();
                assertEquals(10, calc.add(2, 3));
            }
        }
        """;

    @Nested
    @DisplayName("Compilation Scenarios")
    class CompilationScenarios {

        @Test
        @DisplayName("Should report COMPILE_ERROR for malformed source")
        void shouldReportCompileErrorForMalformedSource() {
            Map<String, String> sources = Map.of(
                "Broken", "public class Broken { this is not valid Java }"
            );
            ExecutionResult result = judge.compileAndRun(sources, Set.of("Broken"));

            assertEquals(ExecutionResultType.COMPILE_ERROR, result.getType());
            assertFalse(result.getDiagnostics().isEmpty());
        }

        @Test
        @DisplayName("Should report COMPILE_ERROR when no source files provided")
        void shouldReportErrorForEmptySource() {
            ExecutionResult result = judge.compileAndRun(Map.of(), Set.of("Test"));

            assertEquals(ExecutionResultType.COMPILE_ERROR, result.getType());
        }

        @Test
        @DisplayName("Should report COMPILE_ERROR when no test classes specified")
        void shouldReportErrorForNoTestClasses() {
            ExecutionResult result = judge.compileAndRun(
                Map.of("Calc", CALCULATOR_SOURCE), Set.of());

            assertEquals(ExecutionResultType.COMPILE_ERROR, result.getType());
        }
    }

    @Nested
    @DisplayName("Test Execution Scenarios")
    class TestExecutionScenarios {

        @Test
        @DisplayName("Should report TEST_PASSED when all tests pass")
        void shouldReportTestPassed() {
            Map<String, String> sources = Map.of(
                "Calculator", CALCULATOR_SOURCE,
                "CalculatorTest", PASSING_TEST_SOURCE
            );
            ExecutionResult result = judge.compileAndRun(sources, Set.of("CalculatorTest"));

            assertEquals(ExecutionResultType.TEST_PASSED, result.getType());
            assertTrue(result.getDiagnostics().stream().anyMatch(
                d -> d.contains("passed") && d.contains("2")));
        }

        @Test
        @DisplayName("Should report TEST_FAILED when a test assertion fails")
        void shouldReportTestFailed() {
            Map<String, String> sources = Map.of(
                "Calculator", CALCULATOR_SOURCE,
                "CalculatorFailingTest", FAILING_TEST_SOURCE
            );
            ExecutionResult result = judge.compileAndRun(sources, Set.of("CalculatorFailingTest"));

            assertEquals(ExecutionResultType.TEST_FAILED, result.getType());
            assertTrue(result.getDiagnostics().stream().anyMatch(
                d -> d.contains("FAIL") || d.contains("failed")));
        }

        @Test
        @DisplayName("Should report TEST_FAILED when no @Test methods exist")
        void shouldReportNoTestsFound() {
            Map<String, String> sources = Map.of(
                "Calculator", CALCULATOR_SOURCE
            );
            ExecutionResult result = judge.compileAndRun(sources, Set.of("Calculator"));

            assertEquals(ExecutionResultType.TEST_FAILED, result.getType());
            assertTrue(result.getDiagnostics().stream().anyMatch(
                d -> d.contains("No tests found")));
        }
    }

    @Nested
    @DisplayName("Timeout Scenarios")
    class TimeoutScenarios {

        @Test
        @DisplayName("Should timeout on infinite loop")
        void shouldTimeoutOnInfiniteLoop() {
            String infiniteLoopTest = """
                import org.junit.jupiter.api.Test;
                import static org.junit.jupiter.api.Assertions.*;

                public class InfiniteTest {
                    @Test
                    void testRunsForever() throws Exception {
                        while (true) {
                            Thread.sleep(100);
                        }
                    }
                }
                """;

            Map<String, String> sources = Map.of("InfiniteTest", infiniteLoopTest);
            ExecutionResult result = judge.compileAndRun(sources, Set.of("InfiniteTest"));

            assertEquals(ExecutionResultType.TEST_FAILED, result.getType());
            assertTrue(result.getDiagnostics().stream().anyMatch(
                d -> d.contains("timed out")));
        }
    }
}
