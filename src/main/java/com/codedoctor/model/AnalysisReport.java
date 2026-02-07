package com.codedoctor.model;
import java.util.ArrayList;
import java.util.List;

public class AnalysisReport {
    public List<Issue> issues = new ArrayList<>();
    public int score = 100;
    public String aiSuggestion;
}