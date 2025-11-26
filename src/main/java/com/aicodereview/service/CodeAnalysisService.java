package com.aicodereview.service;


import com.aicodereview.dto.*;
import com.aicodereview.entity.*;
import com.aicodereview.repository.CodeAnalysisRequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class CodeAnalysisService {
	
	
private static final Logger logger = LoggerFactory.getLogger(CodeAnalysisService.class);
    
    @Value("${analyzer.service.url:http://localhost:3001}")
    private String analyzerServiceUrl;
    
    @Autowired
    private CodeAnalysisRequestRepository repository;
    
    @Autowired
    private AstAnalyzerService astAnalyzerService;
    
    @Autowired
    private ClaudeService claudeService;
    
    /**
     * Main method to analyze code
     * @param requestDto The code analysis request
     * @return Analysis results
     */
    public AnalysisResultDto analyzeCode(CodeAnalysisRequestDto requestDto) {
        logger.info("🔍 Starting analysis for file: {}, language: {}", 
                   requestDto.getFileName(), requestDto.getLanguage());
        
        try {
            // 1. Save request to database
            CodeAnalysisRequest request = createAndSaveRequest(requestDto);
            
            // 2. Update status to processing
            request.setStatus(AnalysisStatus.PROCESSING);
            repository.save(request);
            
            // 3. Perform AST analysis
            logger.info("📊 Performing static analysis...");
            AstAnalysisResult astResult = astAnalyzerService.analyzeCode(
                requestDto.getCode(), 
                requestDto.getLanguage()
            );
            
            // 4. Convert AST issues to entities and save
            List<CodeIssue> issues = convertToIssueEntities(astResult.getIssues(), request);
            request.setIssues(issues);
            request.setLinesOfCode(astResult.getMetrics().getLinesOfCode());
            request.setComplexityScore(astResult.getMetrics().getComplexity());
            
            // 5. Get AI insights (async, don't block if it fails)
            String aiInsights = getAiInsights(requestDto.getCode(), issues);
            request.setAiInsights(aiInsights);
            
            // 6. Update status to completed
            request.setStatus(AnalysisStatus.COMPLETED);
            repository.save(request);
            
            logger.info("✅ Analysis completed for request ID: {}", request.getId());
            
            // 7. Convert to DTO and return
            return convertToResultDto(request, astResult);
            
        } catch (Exception e) {
            logger.error("❌ Analysis failed for file: {}", requestDto.getFileName(), e);
            throw new RuntimeException("Analysis failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get analysis history
     */
    public List<AnalysisResultDto> getAnalysisHistory() {
        logger.info("📋 Fetching analysis history");
        
        List<CodeAnalysisRequest> requests = repository.findAll()
            .stream()
            .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
            .limit(50) // Last 50 analyses
            .collect(Collectors.toList());
        
        return requests.stream()
            .map(this::convertToResultDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get analysis by ID
     */
    public AnalysisResultDto getAnalysisById(Long id) {
        logger.info("🔍 Fetching analysis with ID: {}", id);
        
        CodeAnalysisRequest request = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Analysis not found with ID: " + id));
        
        return convertToResultDto(request);
    }
    
    /**
     * Get analysis statistics
     */
    public Map<String, Object> getAnalysisStatistics() {
        logger.info("📈 Calculating analysis statistics");
        
        long totalRequests = repository.count();
        long completedRequests = repository.countByStatus(AnalysisStatus.COMPLETED);
        long failedRequests = repository.countByStatus(AnalysisStatus.FAILED);
        
        return Map.of(
            "totalAnalyses", totalRequests,
            "completedAnalyses", completedRequests,
            "failedAnalyses", failedRequests,
            "successRate", totalRequests > 0 ? (double) completedRequests / totalRequests * 100 : 0
        );
    }
    
    // ===== PRIVATE HELPER METHODS =====
    
    private CodeAnalysisRequest createAndSaveRequest(CodeAnalysisRequestDto dto) {
        CodeAnalysisRequest request = new CodeAnalysisRequest(
            dto.getFileName(),
            dto.getLanguage(),
            dto.getCode()
        );
        return repository.save(request);
    }
    
    private List<CodeIssue> convertToIssueEntities(List<AstIssue> astIssues, CodeAnalysisRequest request) {
        return astIssues.stream()
            .map(astIssue -> {
                CodeIssue issue = new CodeIssue();
                issue.setType(IssueType.valueOf(astIssue.getType().toUpperCase()));
                issue.setSeverity(Severity.valueOf(astIssue.getSeverity().toUpperCase()));
                issue.setMessage(astIssue.getMessage());
                issue.setLineNumber(astIssue.getLine());
                issue.setColumnNumber(astIssue.getColumn());
                issue.setSuggestion(astIssue.getSuggestion());
                issue.setRequest(request);
                return issue;
            })
            .collect(Collectors.toList());
    }
    
    private String getAiInsights(String code, List<CodeIssue> issues) {
        try {
            logger.info("🤖 Getting AI insights from Claude...");
            return claudeService.analyzeCode(code, issues);
        } catch (Exception e) {
            logger.warn("⚠️ AI insights failed, continuing without them: {}", e.getMessage());
            return "AI insights temporarily unavailable";
        }
    }
    
    private AnalysisResultDto convertToResultDto(CodeAnalysisRequest request, AstAnalysisResult astResult) {
        AnalysisResultDto dto = new AnalysisResultDto(
            request.getId(),
            request.getFileName(),
            request.getLanguage()
        );
        dto.setAnalyzedAt(request.getCreatedAt());
        dto.setStatus(request.getStatus().name());
        dto.setAiInsights(request.getAiInsights());
        
        // Convert issues
        List<CodeIssueDto> issueDtos = request.getIssues().stream()
            .map(this::convertToIssueDto)
            .collect(Collectors.toList());
        dto.setIssues(issueDtos);
        
        // Set metrics
        CodeMetricsDto metricsDto = new CodeMetricsDto(
            astResult.getMetrics().getLinesOfCode(),
            astResult.getMetrics().getComplexity(),
            astResult.getMetrics().getFunctions()
        );
        
        // Calculate issue statistics
        long criticalCount = request.getIssues().stream()
            .filter(issue -> issue.getSeverity() == Severity.CRITICAL)
            .count();
        
        metricsDto.setCriticalIssues((int) criticalCount);
        metricsDto.setTotalIssues(request.getIssues().size());
        
        dto.setMetrics(metricsDto);
        
        return dto;
    }
    
    private AnalysisResultDto convertToResultDto(CodeAnalysisRequest request) {
        AnalysisResultDto dto = new AnalysisResultDto(
            request.getId(),
            request.getFileName(),
            request.getLanguage()
        );
        dto.setAnalyzedAt(request.getCreatedAt());
        dto.setStatus(request.getStatus().name());
        dto.setAiInsights(request.getAiInsights());
        
        // Convert issues
        List<CodeIssueDto> issueDtos = request.getIssues().stream()
            .map(this::convertToIssueDto)
            .collect(Collectors.toList());
        dto.setIssues(issueDtos);
        
        // Create basic metrics
        CodeMetricsDto metricsDto = new CodeMetricsDto(
            request.getLinesOfCode(),
            request.getComplexityScore(),
            0 // Functions count not stored separately yet
        );
        
        long criticalCount = request.getIssues().stream()
            .filter(issue -> issue.getSeverity() == Severity.CRITICAL)
            .count();
        
        metricsDto.setCriticalIssues((int) criticalCount);
        metricsDto.setTotalIssues(request.getIssues().size());
        
        dto.setMetrics(metricsDto);
        
        return dto;
    }
    
    private CodeIssueDto convertToIssueDto(CodeIssue issue) {
        CodeIssueDto dto = new CodeIssueDto(
            issue.getType().name().toLowerCase(),
            issue.getSeverity().name().toLowerCase(),
            issue.getMessage(),
            issue.getLineNumber()
        );
        dto.setColumnNumber(issue.getColumnNumber());
        dto.setSuggestion(issue.getSuggestion());
        return dto;
    }

}
