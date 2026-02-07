package com.codedoctor.service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.codedoctor.model.Issue;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.stmt.CatchClause;

@Service
public class ASTService {
    public List<Issue> analyze(MultipartFile file) throws Exception {
        List<Issue> issues = new ArrayList<>();
        try (InputStream is = file.getInputStream()) {
            CompilationUnit cu = StaticJavaParser.parse(is);

            // 1. Detect Long Methods (> 40 lines)
            cu.findAll(MethodDeclaration.class).forEach(m -> {
                if (m.getBegin().isPresent() && m.getEnd().isPresent()) {
                    int lines = m.getEnd().get().line - m.getBegin().get().line;
                    if (lines > 40) {
                        issues.add(new Issue(file.getOriginalFilename(), 
                            "Long method: " + m.getNameAsString() + " (" + lines + " lines)", "MAJOR"));
                    }
                }
                // 2. Detect Excessive Parameters (> 4)
                if (m.getParameters().size() > 4) {
                    issues.add(new Issue(file.getOriginalFilename(), 
                        "Too many parameters in " + m.getNameAsString(), "MINOR"));
                }
            });

            // 3. Detect Empty Catch Blocks (Silent Errors)
            cu.findAll(CatchClause.class).forEach(c -> {
                if (c.getBody().getStatements().isEmpty()) {
                    issues.add(new Issue(file.getOriginalFilename(), 
                        "Empty catch block detected - this hides bugs!", "MAJOR"));
                }
            });
        }
        return issues;
    }
}