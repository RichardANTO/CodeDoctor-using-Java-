package com.codedoctor.model;

public class Issue {
    public String fileName;
    public String message;
    public String severity;

    public Issue(String fileName, String message, String severity) {
        this.fileName = fileName;
        this.message = message;
        this.severity = severity;
    }

    // Add this getter so the Controller can find it!
    public String getSeverity() {
        return severity;
    }
}