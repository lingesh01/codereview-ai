package com.aicodereview.service;

import com.aicodereview.entity.CodeIssue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class ClaudeService {
    
    private static final Logger logger = LoggerFactory.getLogger(ClaudeService.class);
    
    @Value("${claude.api.url:https://api.anthropic.com/v1/messages}")
    private String claudeApiUrl;
    
    @Value("${claude.api.key:#{null}}")
    private String apiKey;
    
    private final WebClient webClient;
    
    public ClaudeService() {
        this.webClient = WebClient.builder()
            .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
            .build();
    }
    
    public String analyzeCode(String code, List<CodeIssue> existingIssues) {
        logger.info("🤖 Requesting AI analysis from Claude");
        
        if (apiKey == null || apiKey.trim().isEmpty()) {
            logger.warn("⚠️ Claude API key not configured, returning mock insights");
            return generateMockInsights(code, existingIssues);
        }
        
        try {
            String prompt = buildAnalysisPrompt(code, existingIssues);
            
            Map<String, Object> requestBody = Map.of(
                "model", "claude-3-haiku-20240307",
                "max_tokens", 1000,
                "messages", List.of(
                    Map.of("role", "user", "content", prompt)
                )
            );
            
            Mono<Map> response = webClient.post()
                .uri(claudeApiUrl)
                .header("Content-Type", "application/json")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(30));
            
            Map<String, Object> result = response.block();
            
            if (result != null && result.containsKey("content")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> content = (List<Map<String, Object>>) result.get("content");
                if (!content.isEmpty()) {
                    return (String) content.get(0).get("text");
                }
            }
            
            logger.warn("⚠️ Unexpected Claude API response format, using fallback");
            return generateMockInsights(code, existingIssues);
            
        } catch (Exception e) {
            logger.error("❌ Failed to get Claude analysis: {}", e.getMessage());
            return generateMockInsights(code, existingIssues);
        }
    }
    
    private String buildAnalysisPrompt(String code, List<CodeIssue> existingIssues) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Please analyze the following code and provide insights:\n\n");
        prompt.append("```\n").append(code).append("\n```\n\n");
        
        if (!existingIssues.isEmpty()) {
            prompt.append("Static analysis found these issues:\n");
            for (CodeIssue issue : existingIssues) {
                prompt.append("- Line ").append(issue.getLineNumber())
                      .append(": ").append(issue.getMessage()).append("\n");
            }
            prompt.append("\n");
        }
        
        prompt.append("Please provide:\n");
        prompt.append("1. Overall code quality assessment\n");
        prompt.append("2. Suggestions for improvement\n");
        prompt.append("3. Best practices recommendations\n");
        prompt.append("4. Any security concerns\n");
        prompt.append("\nKeep the response concise and actionable.");
        
        return prompt.toString();
    }
    
    private String generateMockInsights(String code, List<CodeIssue> existingIssues) {
        StringBuilder insights = new StringBuilder();
        
        insights.append("## AI Code Analysis\n\n");
        
        // Overall assessment
        if (existingIssues.isEmpty()) {
            insights.append("✅ **Overall Quality**: Good - No major issues detected by static analysis.\n\n");
        } else if (existingIssues.size() <= 3) {
            insights.append("⚠️ **Overall Quality**: Fair - A few issues detected that should be addressed.\n\n");
        } else {
            insights.append("❌ **Overall Quality**: Needs improvement - Multiple issues detected.\n\n");
        }
        
        // Issue summary
        if (!existingIssues.isEmpty()) {
            insights.append("### Issues Summary:\n");
            long criticalCount = existingIssues.stream().filter(i -> i.getSeverity().name().equals("CRITICAL")).count();
            long highCount = existingIssues.stream().filter(i -> i.getSeverity().name().equals("HIGH")).count();
            long mediumCount = existingIssues.stream().filter(i -> i.getSeverity().name().equals("MEDIUM")).count();
            long lowCount = existingIssues.stream().filter(i -> i.getSeverity().name().equals("LOW")).count();
            
            if (criticalCount > 0) insights.append("- 🚨 Critical issues: ").append(criticalCount).append("\n");
            if (highCount > 0) insights.append("- ⚠️ High priority issues: ").append(highCount).append("\n");
            if (mediumCount > 0) insights.append("- 📋 Medium priority issues: ").append(mediumCount).append("\n");
            if (lowCount > 0) insights.append("- 📝 Low priority issues: ").append(lowCount).append("\n");
            
            insights.append("\n");
        }
        
        // Generic recommendations
        insights.append("### Recommendations:\n");
        insights.append("- 📖 Follow language-specific style guides\n");
        insights.append("- 🧪 Add unit tests for better coverage\n");
        insights.append("- 📝 Include clear documentation and comments\n");
        insights.append("- 🔒 Review security best practices\n");
        insights.append("- ⚡ Consider performance optimizations\n\n");
        
        insights.append("*Note: This is a mock analysis. Configure Claude API key for detailed AI insights.*");
        
        return insights.toString();
    }
}