package com.aicodereview.dto;

import java.util.List;

public class AstAnalysisResult {
    private List<AstIssue> issues;
    private CodeMetricsDto metrics;
    
    public AstAnalysisResult() {}
    
    public AstAnalysisResult(List<AstIssue> issues, CodeMetricsDto metrics) {
        this.issues = issues;
        this.metrics = metrics;
    }
    
    public List<AstIssue> getIssues() { return issues; }
    public void setIssues(List<AstIssue> issues) { this.issues = issues; }
    
    public CodeMetricsDto getMetrics() { return metrics; }
    public void setMetrics(CodeMetricsDto metrics) { this.metrics = metrics; }
}