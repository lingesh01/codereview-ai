package com.aicodereview.dto;

public class CodeIssueDto {
	
	  private String type;
	    private String severity;
	    private String message;
	    private Integer lineNumber;
	    private Integer columnNumber;
	    private String suggestion;
	    
	    // Constructors
	    public CodeIssueDto() {}
	    
	    public CodeIssueDto(String type, String severity, String message, Integer lineNumber) {
	        this.type = type;
	        this.severity = severity;
	        this.message = message;
	        this.lineNumber = lineNumber;
	    }
	    
	    // Getters and Setters
	    public String getType() { return type; }
	    public void setType(String type) { this.type = type; }
	    
	    public String getSeverity() { return severity; }
	    public void setSeverity(String severity) { this.severity = severity; }
	    
	    public String getMessage() { return message; }
	    public void setMessage(String message) { this.message = message; }
	    
	    public Integer getLineNumber() { return lineNumber; }
	    public void setLineNumber(Integer lineNumber) { this.lineNumber = lineNumber; }
	    
	    public Integer getColumnNumber() { return columnNumber; }
	    public void setColumnNumber(Integer columnNumber) { this.columnNumber = columnNumber; }
	    
	    public String getSuggestion() { return suggestion; }
	    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }

}
