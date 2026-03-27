package data;

import model.Question;
import model.TestCase;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class QuestionBank {
    private List<Question> questions;

    public QuestionBank() {
        questions = new ArrayList<>();
        initializeQuestions();
    }

    private void initializeQuestions() {
        // Q1: Two Sum
        List<TestCase> tc1 = new ArrayList<>();
        tc1.add(new TestCase("2 7 11 15\n9", "0 1", "Basic test case"));
        tc1.add(new TestCase("3 2 4\n6", "1 2", "Unordered array"));
        questions.add(new Question(1, "Two Sum", 
            "Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target.\nAssume each input has exactly one solution.\nInput format: first line is space separated array elements, second line is target.", 
            "Google", "Arrays", "Easy", 
            "public static int[] twoSum(int[] nums, int target)", 
            "import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String[] parts = sc.nextLine().trim().split(\"\\\\s+\");\n        int[] nums = new int[parts.length];\n        for (int i=0; i<parts.length; i++) nums[i] = Integer.parseInt(parts[i]);\n        int target = sc.nextInt();\n        int[] res = twoSum(nums, target);\n        System.out.println(res[0] + \" \" + res[1]);\n    }\n    public static int[] twoSum(int[] nums, int target) {\n        // write your code here\n        return new int[]{0,0};\n    }\n}", 
            tc1));

        // Q2: Reverse String
        List<TestCase> tc2 = new ArrayList<>();
        tc2.add(new TestCase("hello", "olleh", "Basic string"));
        tc2.add(new TestCase("Java", "avaJ", "Mixed case"));
        questions.add(new Question(2, "Reverse String", 
            "Write a function that reverses a string. The input string is given via standard input.", 
            "Amazon", "Strings", "Easy", 
            "public static String reverseString(String s)", 
            "import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        if(sc.hasNextLine()) {\n            String s = sc.nextLine();\n            System.out.println(reverseString(s));\n        }\n    }\n    public static String reverseString(String s) {\n        // write your code here\n        return \"\";\n    }\n}", 
            tc2));

        // Q3: Palindrome Check
        List<TestCase> tc3 = new ArrayList<>();
        tc3.add(new TestCase("racecar", "true", "Valid palindrome"));
        tc3.add(new TestCase("hello", "false", "Not a palindrome"));
        questions.add(new Question(3, "Palindrome Check", 
            "Given a string, return true if it is a palindrome, false otherwise.", 
            "Microsoft", "Strings", "Easy", 
            "public static boolean isPalindrome(String s)", 
            "import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        if(sc.hasNextLine()) {\n            String s = sc.nextLine();\n            System.out.println(isPalindrome(s));\n        }\n    }\n    public static boolean isPalindrome(String s) {\n        // write your code here\n        return false;\n    }\n}", 
            tc3));

        // Q4: Factorial
        List<TestCase> tc4 = new ArrayList<>();
        tc4.add(new TestCase("5", "120", "Small number"));
        tc4.add(new TestCase("0", "1", "Zero edge case"));
        questions.add(new Question(4, "Factorial", 
            "Calculate the factorial of a given non-negative integer n.", 
            "TCS", "Math", "Easy", 
            "public static int factorial(int n)", 
            "import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        if(sc.hasNextInt()) {\n            int n = sc.nextInt();\n            System.out.println(factorial(n));\n        }\n    }\n    public static int factorial(int n) {\n        // write your code here\n        return 0;\n    }\n}", 
            tc4));

        // Q5: Fibonacci Number
        List<TestCase> tc5 = new ArrayList<>();
        tc5.add(new TestCase("4", "3", "F(4) = 3"));
        tc5.add(new TestCase("10", "55", "F(10) = 55"));
        questions.add(new Question(5, "Fibonacci Number", 
            "The Fibonacci numbers, commonly denoted F(n) form a sequence, such that each number is the sum of the two preceding ones, starting from 0 and 1. Given n, calculate F(n).", 
            "Google", "Math", "Medium", 
            "public static int fib(int n)", 
            "import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        if(sc.hasNextInt()) {\n            int n = sc.nextInt();\n            System.out.println(fib(n));\n        }\n    }\n    public static int fib(int n) {\n        // write your code here\n        return 0;\n    }\n}", 
            tc5));

        // Q6: Find Maximum
        List<TestCase> tc6 = new ArrayList<>();
        tc6.add(new TestCase("1 5 3 9 2", "9", "Positive numbers"));
        tc6.add(new TestCase("-5 -2 -10 -1", "-1", "Negative numbers"));
        questions.add(new Question(6, "Find Maximum", 
            "Find the maximum element in an array of integers. Input format: space separated integers.", 
            "Amazon", "Arrays", "Easy", 
            "public static int findMax(int[] nums)", 
            "import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        if(!sc.hasNextLine()) return;\n        String[] parts = sc.nextLine().trim().split(\"\\\\s+\");\n        int[] nums = new int[parts.length];\n        for (int i=0; i<parts.length; i++) nums[i] = Integer.parseInt(parts[i]);\n        System.out.println(findMax(nums));\n    }\n    public static int findMax(int[] nums) {\n        // write your code here\n        return 0;\n    }\n}", 
            tc6));

        // Q7: Binary Search
        List<TestCase> tc7 = new ArrayList<>();
        tc7.add(new TestCase("-1 0 3 5 9 12\n9", "4", "Target exists"));
        tc7.add(new TestCase("-1 0 3 5 9 12\n2", "-1", "Target does not exist"));
        questions.add(new Question(7, "Binary Search", 
            "Given an array of integers nums which is sorted in ascending order, and an integer target, write a function to search target in nums. If target exists, then return its index. Otherwise, return -1.\nInput: Space separated sorted array elements on first line, target on second line.", 
            "Microsoft", "Searching", "Medium", 
            "public static int search(int[] nums, int target)", 
            "import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        if(!sc.hasNextLine()) return;\n        String[] parts = sc.nextLine().trim().split(\"\\\\s+\");\n        int[] nums = new int[parts.length];\n        for (int i=0; i<parts.length; i++) nums[i] = Integer.parseInt(parts[i]);\n        int target = sc.nextInt();\n        System.out.println(search(nums, target));\n    }\n    public static int search(int[] nums, int target) {\n        // write your code here\n        return -1;\n    }\n}", 
            tc7));

        // Q8: Bubble Sort
        List<TestCase> tc8 = new ArrayList<>();
        tc8.add(new TestCase("5 1 4 2 8", "1 2 4 5 8", "Random order"));
        tc8.add(new TestCase("1 2 3", "1 2 3", "Already sorted"));
        questions.add(new Question(8, "Bubble Sort", 
            "Sort an array of integers in ascending order. Output the sorted array as space-separated values.", 
            "TCS", "Sorting", "Medium", 
            "public static void bubbleSort(int[] nums)", 
            "import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        if(!sc.hasNextLine()) return;\n        String[] parts = sc.nextLine().trim().split(\"\\\\s+\");\n        int[] nums = new int[parts.length];\n        for (int i=0; i<parts.length; i++) nums[i] = Integer.parseInt(parts[i]);\n        bubbleSort(nums);\n        StringBuilder sb = new StringBuilder();\n        for(int i=0; i<nums.length; i++) sb.append(nums[i]).append(i == nums.length - 1 ? \"\" : \" \");\n        System.out.println(sb.toString());\n    }\n    public static void bubbleSort(int[] nums) {\n        // write your code here\n    }\n}", 
            tc8));

        // Q9: Count Vowels
        List<TestCase> tc9 = new ArrayList<>();
        tc9.add(new TestCase("hello world", "3", "Mixed string"));
        tc9.add(new TestCase("rhythm", "0", "No vowels"));
        questions.add(new Question(9, "Count Vowels", 
            "Count the number of vowels (a, e, i, o, u) in a given string. Input might contain spaces.", 
            "Google", "Strings", "Easy", 
            "public static int countVowels(String s)", 
            "import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        if(!sc.hasNextLine()) { System.out.println(0); return; }\n        String s = sc.nextLine();\n        System.out.println(countVowels(s));\n    }\n    public static int countVowels(String s) {\n        // write your code here\n        return 0;\n    }\n}", 
            tc9));

        // Q10: Power of Two
        List<TestCase> tc10 = new ArrayList<>();
        tc10.add(new TestCase("16", "true", "Valid power of two"));
        tc10.add(new TestCase("3", "false", "Not power of two"));
        questions.add(new Question(10, "Power of Two", 
            "Given an integer n, return true if it is a power of two. Otherwise, return false.", 
            "Amazon", "Math", "Medium", 
            "public static boolean isPowerOfTwo(int n)", 
            "import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        if(sc.hasNextInt()) {\n            int n = sc.nextInt();\n            System.out.println(isPowerOfTwo(n));\n        }\n    }\n    public static boolean isPowerOfTwo(int n) {\n        // write your code here\n        return false;\n    }\n}", 
            tc10));
    }

    public List<Question> getAllQuestions() {
        return questions;
    }

    public List<Question> getFilteredQuestions(String company, String topic, String difficulty) {
        return questions.stream()
                .filter(q -> ("All".equalsIgnoreCase(company) || q.getCompany().equalsIgnoreCase(company)))
                .filter(q -> ("All".equalsIgnoreCase(topic) || q.getTopic().equalsIgnoreCase(topic)))
                .filter(q -> ("All".equalsIgnoreCase(difficulty) || q.getDifficulty().equalsIgnoreCase(difficulty)))
                .collect(Collectors.toList());
    }

    public Question getQuestionById(int id) {
        return questions.stream()
                .filter(q -> q.getId() == id)
                .findFirst()
                .orElse(null);
    }
}
