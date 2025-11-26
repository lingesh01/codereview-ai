package com.aicodereview.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI aiCodeReviewerOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("AI Code Reviewer API")
                .description("REST API for AI-powered code analysis and review")
                .version("v1.0.0")
                .contact(new Contact()
                    .name("AI Code Reviewer Team")
                    .email("support@aicodereview.com")
                )
            )
            .servers(List.of(
                new Server().url("http://localhost:8080").description("Development server"),
                new Server().url("https://api.aicodereview.com").description("Production server")
            ));
    }
}