package com.aicodereview.dto;

public class CodeMetricsDto {

	  
    private Integer linesOfCode;
    private Integer complexity;
    private Integer functions;
    private Integer criticalIssues;
    private Integer totalIssues;
    
    // Constructors
    public CodeMetricsDto() {}
    
    public CodeMetricsDto(Integer linesOfCode, Integer complexity, Integer functions) {
        this.linesOfCode = linesOfCode;
        this.complexity = complexity;
        this.functions = functions;
    }
    
    // Getters and Setters
    public Integer getLinesOfCode() { return linesOfCode; }
    public void setLinesOfCode(Integer linesOfCode) { this.linesOfCode = linesOfCode; }
    
    public Integer getComplexity() { return complexity; }
    public void setComplexity(Integer complexity) { this.complexity = complexity; }
    
    public Integer getFunctions() { return functions; }
    public void setFunctions(Integer functions) { this.functions = functions; }
    
    public Integer getCriticalIssues() { return criticalIssues; }
    public void setCriticalIssues(Integer criticalIssues) { this.criticalIssues = criticalIssues; }
    
    public Integer getTotalIssues() { return totalIssues; }
    public void setTotalIssues(Integer totalIssues) { this.totalIssues = totalIssues; }
}
