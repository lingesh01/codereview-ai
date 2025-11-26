package com.aicodereview.dto;


import java.time.LocalDateTime;
import java.util.List;

public class AnalysisResultDto {
	
	
	  private Long requestId;
	    private String fileName;
	    private String language;
	    private LocalDateTime analyzedAt;
	    private List<CodeIssueDto> issues;
	    private String aiInsights;
	    private CodeMetricsDto metrics;
	    private String status;
	    
	    // Constructors
	    public AnalysisResultDto() {}
	    
	    public AnalysisResultDto(Long requestId, String fileName, String language) {
	        this.requestId = requestId;
	        this.fileName = fileName;
	        this.language = language;
	        this.analyzedAt = LocalDateTime.now();
	    }
	    
	    // Getters and Setters
	    public Long getRequestId() { return requestId; }
	    public void setRequestId(Long requestId) { this.requestId = requestId; }
	    
	    public String getFileName() { return fileName; }
	    public void setFileName(String fileName) { this.fileName = fileName; }
	    
	    public String getLanguage() { return language; }
	    public void setLanguage(String language) { this.language = language; }
	    
	    public LocalDateTime getAnalyzedAt() { return analyzedAt; }
	    public void setAnalyzedAt(LocalDateTime analyzedAt) { this.analyzedAt = analyzedAt; }
	    
	    public List<CodeIssueDto> getIssues() { return issues; }
	    public void setIssues(List<CodeIssueDto> issues) { this.issues = issues; }
	    
	    public String getAiInsights() { return aiInsights; }
	    public void setAiInsights(String aiInsights) { this.aiInsights = aiInsights; }
	    
	    public CodeMetricsDto getMetrics() { return metrics; }
	    public void setMetrics(CodeMetricsDto metrics) { this.metrics = metrics; }
	    
	    public String getStatus() { return status; }
	    public void setStatus(String status) { this.status = status; }

}
