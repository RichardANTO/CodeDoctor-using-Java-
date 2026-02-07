package com.codedoctor.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

import org.springframework.stereotype.Service;

@Service
public class ExecutionService {
    public String runCode(String code, String fileName) {
        try {
            Path tempDir = Files.createTempDirectory("doctor_exec");
            Path javaFile = tempDir.resolve(fileName);
            Files.writeString(javaFile, code);

            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) return "System Error: JDK not found (Required for running code).";
            
            int compilationResult = compiler.run(null, null, null, javaFile.toString());
            if (compilationResult != 0) return "Compilation Error: Code cannot run due to syntax errors.";

            String className = fileName.replace(".java", "");
            Process process = new ProcessBuilder("java", "-cp", tempDir.toString(), className).start();
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            return output.length() > 0 ? output.toString() : "Success: Code executed (No console output).";
        } catch (Exception e) {
            return "Runner Error: " + e.getMessage();
        }
    }
}