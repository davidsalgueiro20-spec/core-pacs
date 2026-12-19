package com.undima.core_pacs.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class VertexAiStartupCheck {
    @Value("${spring.ai.vertexai.gemini.project-id}")
    private String projectId;

    @Value("${spring.ai.vertexai.gemini.location}")
    private String location;

    @Bean
    public CommandLineRunner logVertexConfig() {
        return args -> {
            log.info(">>> Initializing Vertex AI Gemini Integration <<<");
            log.info("GCP Project ID: {}", projectId);
            log.info("GCP Location: {}", location);
        };
    }
}
