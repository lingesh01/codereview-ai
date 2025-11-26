package com.aicodereview.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "code_analysis_requests")
public class CodeAnalysisRequest {
	
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	    
	    @Column(name = "file_name")
	    private String fileName;
	    
	    @Column(name = "language")
	    private String language;
	    
	    @Lob // Large object for storing code
	    @Column(name = "source_code", columnDefinition = "TEXT")
	    private String code;
	    
	    @Column(name = "created_at")
	    private LocalDateTime createdAt;
	    
	    @Column(name = "analysis_status")
	    @Enumerated(EnumType.STRING)
	    private AnalysisStatus status = AnalysisStatus.PENDING;
	    
	    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	    private List<CodeIssue> issues = new ArrayList<>();
	    
	    @Column(name = "ai_insights", columnDefinition = "TEXT")
	    private String aiInsights;
	    
	    @Column(name = "lines_of_code")
	    private Integer linesOfCode;
	    
	    @Column(name = "complexity_score")
	    private Integer complexityScore;
	    
	    // Constructors
	    public CodeAnalysisRequest() {
	        this.createdAt = LocalDateTime.now();
	    }
	    
	    public CodeAnalysisRequest(String fileName, String language, String code) {
	        this();
	        this.fileName = fileName;
	        this.language = language;
	        this.code = code;
	    }
	    
	    // Getters and Setters
	    public Long getId() { return id; }
	    public void setId(Long id) { this.id = id; }
	    
	    public String getFileName() { return fileName; }
	    public void setFileName(String fileName) { this.fileName = fileName; }
	    
	    public String getLanguage() { return language; }
	    public void setLanguage(String language) { this.language = language; }
	    
	    public String getCode() { return code; }
	    public void setCode(String code) { this.code = code; }
	    
	    public LocalDateTime getCreatedAt() { return createdAt; }
	    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
	    
	    public AnalysisStatus getStatus() { return status; }
	    public void setStatus(AnalysisStatus status) { this.status = status; }
	    
	    public List<CodeIssue> getIssues() { return issues; }
	    public void setIssues(List<CodeIssue> issues) { this.issues = issues; }
	    
	    public String getAiInsights() { return aiInsights; }
	    public void setAiInsights(String aiInsights) { this.aiInsights = aiInsights; }
	    
	    public Integer getLinesOfCode() { return linesOfCode; }
	    public void setLinesOfCode(Integer linesOfCode) { this.linesOfCode = linesOfCode; }
	    
	    public Integer getComplexityScore() { return complexityScore; }
	    public void setComplexityScore(Integer complexityScore) { this.complexityScore = complexityScore; }

}
