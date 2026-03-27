package model;

public class TestCase {
    private String input;
    private String expectedOutput;
    private String description;

    public TestCase(String input, String expectedOutput, String description) {
        this.input = input;
        this.expectedOutput = expectedOutput;
        this.description = description;
    }

    public String getInput() { return input; }
    public String getExpectedOutput() { return expectedOutput; }
    public String getDescription() { return description; }
}
