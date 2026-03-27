package model;

import java.util.List;

public class Question {
    private int id;
    private String title;
    private String description;
    private String company;
    private String topic;
    private String difficulty;
    private String methodSignature;
    private String solutionTemplate;
    private List<TestCase> testCases;

    public Question(int id, String title, String description, String company,
                    String topic, String difficulty, String methodSignature,
                    String solutionTemplate, List<TestCase> testCases) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.company = company;
        this.topic = topic;
        this.difficulty = difficulty;
        this.methodSignature = methodSignature;
        this.solutionTemplate = solutionTemplate;
        this.testCases = testCases;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCompany() { return company; }
    public String getTopic() { return topic; }
    public String getDifficulty() { return difficulty; }
    public String getMethodSignature() { return methodSignature; }
    public String getSolutionTemplate() { return solutionTemplate; }
    public List<TestCase> getTestCases() { return testCases; }
}
