package com.aicodereview.controller;

import com.aicodereview.dto.AnalysisResultDto;
import com.aicodereview.dto.CodeAnalysisRequestDto;
import com.aicodereview.service.CodeAnalysisService;
import com.aicodereview.service.AstAnalyzerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
@Tag(name = "Code Analysis", description = "AI-powered code analysis and review endpoints")
public class CodeAnalysisController {
	
	
	 private static final Logger logger = LoggerFactory.getLogger(CodeAnalysisController.class);
	    
	    @Autowired
	    private CodeAnalysisService analysisService;
	    
	    @Autowired
	    private AstAnalyzerService astAnalyzerService;
	    
	    /**
	     * Main endpoint for code analysis
	     */
	    @Operation(summary = "Analyze code", description = "Performs AI-powered static analysis on the provided code")
	    @ApiResponses(value = {
	        @ApiResponse(responseCode = "200", description = "Analysis completed successfully"),
	        @ApiResponse(responseCode = "400", description = "Invalid request data"),
	        @ApiResponse(responseCode = "500", description = "Internal server error")
	    })
	    @PostMapping("/analyze")
	    public ResponseEntity<?> analyzeCode(@Valid @RequestBody CodeAnalysisRequestDto request) {
	        logger.info("🔍 Analysis request received: {}, language: {}", 
	                   request.getFileName(), request.getLanguage());
	        
	        try {
	            AnalysisResultDto result = analysisService.analyzeCode(request);
	            logger.info("✅ Analysis completed successfully for request ID: {}", result.getRequestId());
	            
	            return ResponseEntity.ok(result);
	            
	        } catch (Exception e) {
	            logger.error("❌ Analysis failed for file: {}", request.getFileName(), e);
	            
	            return ResponseEntity.status(500).body(Map.of(
	                "error", "Analysis failed",
	                "message", e.getMessage(),
	                "timestamp", System.currentTimeMillis()
	            ));
	        }
	    }
	    
	    /**
	     * Get analysis history
	     */
	    @GetMapping("/history")
	    public ResponseEntity<List<AnalysisResultDto>> getAnalysisHistory() {
	        logger.info("📋 Fetching analysis history");
	        
	        try {
	            List<AnalysisResultDto> history = analysisService.getAnalysisHistory();
	            return ResponseEntity.ok(history);
	            
	        } catch (Exception e) {
	            logger.error("❌ Failed to fetch analysis history", e);
	            return ResponseEntity.status(500).build();
	        }
	    }
	    
	    /**
	     * Get specific analysis by ID
	     */
	    @GetMapping("/{id}")
	    public ResponseEntity<?> getAnalysisById(@PathVariable Long id) {
	        logger.info("🔍 Fetching analysis with ID: {}", id);
	        
	        try {
	            AnalysisResultDto result = analysisService.getAnalysisById(id);
	            return ResponseEntity.ok(result);
	            
	        } catch (RuntimeException e) {
	            logger.warn("⚠️ Analysis not found with ID: {}", id);
	            return ResponseEntity.status(404).body(Map.of(
	                "error", "Not found",
	                "message", e.getMessage()
	            ));
	        } catch (Exception e) {
	            logger.error("❌ Failed to fetch analysis with ID: {}", id, e);
	            return ResponseEntity.status(500).body(Map.of(
	                "error", "Internal error",
	                "message", e.getMessage()
	            ));
	        }
	    }
	    
	    /**
	     * Get analysis statistics
	     */
	    @GetMapping("/stats")
	    public ResponseEntity<Map<String, Object>> getStatistics() {
	        logger.info("📈 Fetching analysis statistics");
	        
	        try {
	            Map<String, Object> stats = analysisService.getAnalysisStatistics();
	            return ResponseEntity.ok(stats);
	            
	        } catch (Exception e) {
	            logger.error("❌ Failed to fetch statistics", e);
	            return ResponseEntity.status(500).build();
	        }
	    }
	    
	    /**
	     * Health check endpoint
	     */
	    @GetMapping("/health")
	    public ResponseEntity<Map<String, Object>> healthCheck() {
	        logger.debug("🏥 Health check requested");
	        
	        boolean astServiceHealthy = astAnalyzerService.isHealthy();
	        boolean overallHealthy = astServiceHealthy;
	        
	        Map<String, Object> healthInfo = Map.of(
	            "status", overallHealthy ? "healthy" : "unhealthy",
	            "timestamp", System.currentTimeMillis(),
	            "services", Map.of(
	                "astAnalyzer", astServiceHealthy ? "healthy" : "unhealthy",
	                "database", "healthy", // Assume DB is healthy if we can respond
	                "claude", "optional" // Claude is optional
	            )
	        );
	        
	        return ResponseEntity
	            .status(overallHealthy ? 200 : 503)
	            .body(healthInfo);
	    }
	    
	    /**
	     * Test endpoint with sample data
	     */
	    @GetMapping("/test")
	    public ResponseEntity<?> testAnalysis() {
	        logger.info("🧪 Test analysis requested");
	        
	        CodeAnalysisRequestDto testRequest = new CodeAnalysisRequestDto(
	            "test-sample.js",
	            "javascript",
	            "function badCode() {\n" +
	            "    var x = 1;\n" +
	            "    console.log('Debug: ' + x);\n" +
	            "    eval('alert(\"test\")');\n" +
	            "    for (let i = 0; i < 100; i++) {\n" +
	            "        for (let j = 0; j < 100; j++) {\n" +
	            "            document.querySelector('.item');\n" +
	            "        }\n" +
	            "    }\n" +
	            "}"
	        );
	        
	        try {
	            AnalysisResultDto result = analysisService.analyzeCode(testRequest);
	            return ResponseEntity.ok(Map.of(
	                "message", "Test analysis completed successfully",
	                "result", result
	            ));
	            
	        } catch (Exception e) {
	            logger.error("❌ Test analysis failed", e);
	            return ResponseEntity.status(500).body(Map.of(
	                "error", "Test failed",
	                "message", e.getMessage()
	            ));
	        }
	    }

}
