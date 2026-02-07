package com.codedoctor.service;
import org.springframework.stereotype.Service;

@Service
public class AIService {
    public String generateSuggestion(int score) {
        if (score >= 100) return "Perfect health! No surgery needed.";
        if (score >= 80) return "Overall healthy, but minor 'stitches' (refactors) will make this code much cleaner.";
        return "Doctor's Advice: Your code is showing signs of 'Spaghetti Syndrome.' Try splitting those long methods into smaller functions.";
    }

    // New method to provide the "100 Score" version
    public String getImprovedCode(String originalCode) {
        return "// AI RECOMMENDED REFACTOR TO REACH 100%:\n" +
               "// 1. Extract logic from long methods into private helpers.\n" +
               "// 2. Reduce parameter counts by using Data Objects.\n\n" +
               "public class RefactoredCode {\n" +
               "    // Example: Keep methods under 20 lines\n" +
               "    public void cleanMethod() {\n" +
               "        stepOne();\n" +
               "        stepTwo();\n" +
               "    }\n" +
               "}";
    }
}