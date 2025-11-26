package com.aicodereview.entity;


import jakarta.persistence.*;

@Entity
@Table(name = "code_issues")
public class CodeIssue {
	
	  
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "issue_type")
    private IssueType type;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "severity")
    private Severity severity;
    
    @Column(name = "message", columnDefinition = "TEXT")
    private String message;
    
    @Column(name = "line_number")
    private Integer lineNumber;
    
    @Column(name = "column_number")
    private Integer columnNumber;
    
    @Column(name = "suggestion", columnDefinition = "TEXT")
    private String suggestion;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private CodeAnalysisRequest request;
    
    // Constructors
    public CodeIssue() {}
    
    public CodeIssue(IssueType type, Severity severity, String message, Integer lineNumber) {
        this.type = type;
        this.severity = severity;
        this.message = message;
        this.lineNumber = lineNumber;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public IssueType getType() { return type; }
    public void setType(IssueType type) { this.type = type; }
    
    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public Integer getLineNumber() { return lineNumber; }
    public void setLineNumber(Integer lineNumber) { this.lineNumber = lineNumber; }
    
    public Integer getColumnNumber() { return columnNumber; }
    public void setColumnNumber(Integer columnNumber) { this.columnNumber = columnNumber; }
    
    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
    
    public CodeAnalysisRequest getRequest() { return request; }
    public void setRequest(CodeAnalysisRequest request) { this.request = request; }

}
