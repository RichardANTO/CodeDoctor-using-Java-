package com.codedoctor.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.codedoctor.model.AnalysisReport;
import com.codedoctor.service.ASTService;

@RestController
@RequestMapping("/api")
public class AnalysisController {

    private final ASTService astService;

    public AnalysisController(ASTService astService) {
        this.astService = astService;
    }

    @PostMapping("/analyze")
    public AnalysisReport analyze(@RequestParam("file") MultipartFile file) throws Exception {
        AnalysisReport report = new AnalysisReport();
        report.issues = astService.analyze(file);
        report.score = Math.max(0, 100 - report.issues.size() * 5);
        return report;
    }
}