package com.aicodereview.dto;

public class AstIssue {
    private String type;
    private String severity;
    private String message;
    private Integer line;
    private Integer column;
    private String suggestion;
    
    public AstIssue() {}
    
    public AstIssue(String type, String severity, String message, Integer line) {
        this.type = type;
        this.severity = severity;
        this.message = message;
        this.line = line;
    }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public Integer getLine() { return line; }
    public void setLine(Integer line) { this.line = line; }
    
    public Integer getColumn() { return column; }
    public void setColumn(Integer column) { this.column = column; }
    
    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
}