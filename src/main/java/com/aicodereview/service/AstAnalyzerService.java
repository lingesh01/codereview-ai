package com.aicodereview.service;

import com.aicodereview.dto.AstAnalysisResult;
import com.aicodereview.dto.AstIssue;
import com.aicodereview.dto.CodeMetricsDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class AstAnalyzerService {
    
    private static final Logger logger = LoggerFactory.getLogger(AstAnalyzerService.class);
    

    @Value("${analyzer.service.url:http://localhost:3001}")
    private String analyzerServiceUrl;
    
    @Value("${analyzer.service.timeout:30}")
    private int timeoutSeconds;
    
    private final WebClient webClient;
    
    public AstAnalyzerService() {
        this.webClient = WebClient.builder()
            .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
            .build();
    }
    
    public AstAnalysisResult analyzeCode(String code, String language) {
        logger.info("🔍 Analyzing code with AST analyzer for language: {}", language);
        
        List<AstIssue> issues = new ArrayList<>();
        CodeMetricsDto metrics = calculateMetrics(code);
        
        // Add language-specific analysis
        switch (language.toLowerCase()) {
            case "java":
                issues.addAll(analyzeJava(code));
                break;
            case "javascript":
            case "js":
                issues.addAll(analyzeJavaScript(code));
                break;
            case "python":
                issues.addAll(analyzePython(code));
                break;
            default:
                issues.addAll(analyzeGeneric(code));
        }
        
        logger.info("✅ AST Analysis completed. Found {} issues", issues.size());
        
        return new AstAnalysisResult(issues, metrics);
    }
    
    private CodeMetricsDto calculateMetrics(String code) {
        String[] lines = code.split("\n");
        int linesOfCode = 0;
        int complexity = 1; // Base complexity
        int functions = 0;
        
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("//") && !trimmed.startsWith("*") && !trimmed.startsWith("/*")) {
                linesOfCode++;
            }
            
            // Count complexity keywords
            if (trimmed.matches(".*\\b(if|while|for|switch|catch|&&|\\|\\|)\\b.*")) {
                complexity++;
            }
            
            // Count functions/methods
            if (trimmed.matches(".*\\b(function|def|public|private|protected)\\s+\\w+\\s*\\(.*")) {
                functions++;
            }
        }
        
        return new CodeMetricsDto(linesOfCode, complexity, functions);
    }
    
    private List<AstIssue> analyzeJava(String code) {
        List<AstIssue> issues = new ArrayList<>();
        String[] lines = code.split("\n");
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            int lineNumber = i + 1;
            
            // Check for common Java issues
            if (line.contains("System.out.println")) {
                issues.add(new AstIssue("CODE_SMELL", "LOW", 
                    "Using System.out.println instead of proper logging", lineNumber));
            }
            
            if (line.matches(".*\\bcatch\\s*\\([^)]*\\)\\s*\\{\\s*\\}.*")) {
                issues.add(new AstIssue("BUG", "HIGH", 
                    "Empty catch block - exceptions should be handled properly", lineNumber));
            }
            
            if (line.contains("TODO") || line.contains("FIXME")) {
                issues.add(new AstIssue("CODE_SMELL", "MEDIUM", 
                    "TODO/FIXME comment found - should be addressed", lineNumber));
            }
            
            if (line.matches(".*\\bif\\s*\\([^)]*==\\s*null\\).*")) {
                issues.add(new AstIssue("CODE_SMELL", "MEDIUM", 
                    "Direct null comparison - consider using Objects.isNull()", lineNumber));
            }
        }
        
        return issues;
    }
    
    private List<AstIssue> analyzeJavaScript(String code) {
        List<AstIssue> issues = new ArrayList<>();
        String[] lines = code.split("\n");
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            int lineNumber = i + 1;
            
            if (line.contains("console.log")) {
                issues.add(new AstIssue("CODE_SMELL", "LOW", 
                    "Console.log statement found - consider proper logging", lineNumber));
            }
            
            if (line.matches(".*\\bvar\\s+\\w+.*")) {
                issues.add(new AstIssue("CODE_SMELL", "MEDIUM", 
                    "Use 'let' or 'const' instead of 'var'", lineNumber));
            }
            
            if (line.contains("== ") && !line.contains("=== ")) {
                issues.add(new AstIssue("BUG", "MEDIUM", 
                    "Use strict equality (===) instead of loose equality (==)", lineNumber));
            }
        }
        
        return issues;
    }
    
    private List<AstIssue> analyzePython(String code) {
        List<AstIssue> issues = new ArrayList<>();
        String[] lines = code.split("\n");
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            int lineNumber = i + 1;
            
            if (line.contains("print(")) {
                issues.add(new AstIssue("CODE_SMELL", "LOW", 
                    "Print statement found - consider proper logging", lineNumber));
            }
            
            if (line.trim().equals("pass") && i > 0 && lines[i-1].trim().startsWith("except")) {
                issues.add(new AstIssue("BUG", "HIGH", 
                    "Empty except block with pass - exceptions should be handled", lineNumber));
            }
            
            if (line.contains("import *")) {
                issues.add(new AstIssue("CODE_SMELL", "MEDIUM", 
                    "Avoid wildcard imports - be explicit about what you import", lineNumber));
            }
        }
        
        return issues;
    }
    
    private List<AstIssue> analyzeGeneric(String code) {
        List<AstIssue> issues = new ArrayList<>();
        String[] lines = code.split("\n");
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            int lineNumber = i + 1;
            
            // Generic checks
            if (line.length() > 120) {
                issues.add(new AstIssue("CODE_SMELL", "LOW", 
                    "Line too long (>120 characters) - consider breaking it up", lineNumber));
            }
            
            if (line.contains("TODO") || line.contains("FIXME") || line.contains("HACK")) {
                issues.add(new AstIssue("CODE_SMELL", "LOW", 
                    "TODO/FIXME/HACK comment found - should be addressed", lineNumber));
            }
        }
        
        return issues;
    }
    
    public boolean isHealthy() {
        try {
            logger.debug("🏥 Checking AST service health");
            
            Map<String, Object> response = webClient
                .get()
                .uri(analyzerServiceUrl + "/health")
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(5))
                .block();
            
            return response != null && "healthy".equals(response.get("status"));
            
        } catch (Exception e) {
            logger.warn("⚠️ AST service health check failed: {}", e.getMessage());
            return false;
        }
    }
    
}