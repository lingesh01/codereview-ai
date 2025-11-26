package com.aicodereview;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication
public class AiCodeReviewerBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiCodeReviewerBackendApplication.class, args);
		System.out.println("🚀 AI Code Review API started on http://localhost:8080");
		System.out.println("📖 API Docs: http://localhost:8080/swagger-ui.html");
		System.out.println("🔍 Health Check: http://localhost:8080/actuator/health");

	}

	@Bean
	public WebClient.Builder webClientBuilder() {
		return WebClient.builder();
	}
}
