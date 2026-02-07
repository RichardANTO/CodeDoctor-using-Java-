package com.codedoctor.controller;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.codedoctor.model.AnalysisReport;
import com.codedoctor.model.Issue;
import com.codedoctor.service.AIService;
import com.codedoctor.service.ASTService;
import com.codedoctor.service.ExecutionService;

@Controller
public class WebController {
    private final ASTService astService;
    private final AIService aiService;
    private final ExecutionService executionService;

    public WebController(ASTService astService, AIService aiService, ExecutionService executionService) {
        this.astService = astService;
        this.aiService = aiService;
        this.executionService = executionService;
    }

    @GetMapping("/")
    public String index() { return "index"; }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file, Model model) {
        AnalysisReport report = new AnalysisReport();
        String originalFileName = file.getOriginalFilename();
        
        try {
            String codeContent = new String(file.getBytes(), StandardCharsets.UTF_8);
            model.addAttribute("originalCode", codeContent);
            model.addAttribute("fileName", originalFileName);

            // 1. Capture Output (Dynamic Analysis)
            String output = executionService.runCode(codeContent, originalFileName);
            model.addAttribute("executionOutput", output);

            // 2. Perform AST Analysis (Static Analysis)
            report.issues = astService.analyze(file);
            
            // 3. Scoring
            int penalty = 0;
            for (Issue issue : report.issues) {
                penalty += ("MAJOR".equals(issue.getSeverity())) ? 10 : 2;
            }
            report.score = Math.max(0, 100 - penalty);
            report.aiSuggestion = aiService.generateSuggestion(report.score);
            
            // 4. Generate Alternate Solution
            if (report.score < 100) {
                model.addAttribute("improvedCode", aiService.getImprovedCode(codeContent));
            }

        } catch (Exception e) {
            report.score = 0;
            report.aiSuggestion = "🚨 Doctor's Emergency: This file is unreadable or contains severe syntax errors.";
            if (report.issues == null) report.issues = new ArrayList<>();
            report.issues.add(new Issue(originalFileName, "CRITICAL: Could not parse code.", "CRITICAL"));
        }

        model.addAttribute("report", report);
        return "index";
    }
}