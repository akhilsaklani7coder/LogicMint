package engine;

import model.EvaluationResult;
import model.Question;
import model.TestCase;

import java.util.ArrayList;
import java.util.List;

public class TestEvaluator {
    private CodeCompiler compiler;

    public TestEvaluator() {
        this.compiler = new CodeCompiler();
    }

    public EvaluationResult evaluate(Question question, String userCode) {
        // 1. Compile Code
        String compilationError = compiler.compileCode(userCode);
        if (compilationError != null) {
            return new EvaluationResult(false, compilationError, new ArrayList<>(), 0, "Compilation Error", "Check your syntax. See details above.");
        }

        // 2. Execute Test Cases
        List<EvaluationResult.TestResult> testResults = new ArrayList<>();
        int passedCount = 0;
        List<TestCase> testCases = question.getTestCases();

        for (TestCase tc : testCases) {
            String actualOutput = compiler.executeCode(tc.getInput());
            boolean passed = tc.getExpectedOutput().trim().equals(actualOutput);
            
            if (passed) {
                passedCount++;
            }

            testResults.add(new EvaluationResult.TestResult(
                tc.getDescription(),
                tc.getInput(),
                tc.getExpectedOutput(),
                actualOutput,
                passed
            ));
        }

        // 3. Compute Score
        int totalTests = testCases.size();
        int score = totalTests == 0 ? 0 : (int) (((double) passedCount / totalTests) * 100);

        String verdict;
        if (score == 100) {
            verdict = "Accepted";
        } else if (score > 0) {
            verdict = "Partially Correct";
        } else {
            verdict = "Wrong Answer";
        }

        String aiFeedback = generateStaticAIFeedback(score, verdict);

        return new EvaluationResult(true, null, testResults, score, verdict, aiFeedback);
    }

    private String generateStaticAIFeedback(int score, String verdict) {
        if (score == 100) {
            return "Great solution! Your logic fully satisfies the core requirements. In Phase 3, we will analyze time complexity statically.";
        } else if (score > 0) {
            return "You passed some tests but failed others. Check edge cases like negative values or empty inputs.";
        } else {
            return "Your output completely mismatched. Re-read the problem description and ensure your Output format exactly matches the Expected Output format.";
        }
    }
}
