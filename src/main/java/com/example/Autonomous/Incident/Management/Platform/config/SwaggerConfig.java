package com.example.Autonomous.Incident.Management.Platform.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Autonomous Incident Management Platform")
                        .description("""
                                Production-grade AI-powered incident management platform.
                                
                                ## Features
                                - 🔐 JWT Authentication
                                - 🚨 Autonomous Alert Processing
                                - 🤖 AI-powered Root Cause Analysis (Gemini)
                                - 📊 Real-time Kafka Event Streaming
                                - 📨 Slack Notifications
                                - 🔗 Alert Correlation Engine
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Incident Management Team")
                                .email("admin@example.com"))
                        .license(new License()
                                .name("Apache 2.0")))
                .addSecurityItem(new SecurityRequirement()
                        .addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter your JWT token")));
    }
}