package model;

import java.util.List;

public class EvaluationResult {
    private boolean compiled;
    private String compilationError;
    private List<TestResult> testResults;
    private int score;
    private String verdict;
    private String aiFeedback;

    public EvaluationResult(boolean compiled, String compilationError,
                            List<TestResult> testResults, int score,
                            String verdict, String aiFeedback) {
        this.compiled = compiled;
        this.compilationError = compilationError;
        this.testResults = testResults;
        this.score = score;
        this.verdict = verdict;
        this.aiFeedback = aiFeedback;
    }

    public boolean isCompiled() { return compiled; }
    public String getCompilationError() { return compilationError; }
    public List<TestResult> getTestResults() { return testResults; }
    public int getScore() { return score; }
    public String getVerdict() { return verdict; }
    public String getAiFeedback() { return aiFeedback; }

    public static class TestResult {
        private String testDescription;
        private String input;
        private String expectedOutput;
        private String actualOutput;
        private boolean passed;

        public TestResult(String testDescription, String input,
                          String expectedOutput, String actualOutput, boolean passed) {
            this.testDescription = testDescription;
            this.input = input;
            this.expectedOutput = expectedOutput;
            this.actualOutput = actualOutput;
            this.passed = passed;
        }

        public String getTestDescription() { return testDescription; }
        public String getInput() { return input; }
        public String getExpectedOutput() { return expectedOutput; }
        public String getActualOutput() { return actualOutput; }
        public boolean isPassed() { return passed; }
    }
}
