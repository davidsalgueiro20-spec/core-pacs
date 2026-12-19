package com.undima.core_pacs.config;

import com.google.cloud.vertexai.VertexAI;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vertexai.gemini.VertexAiGeminiChatModel;
import org.springframework.ai.vertexai.gemini.VertexAiGeminiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AiModelConfig {
    @Value("${spring.ai.vertexai.gemini.project-id:${GCP_PROJECT_ID:ai-vertex-project-test-modelo}}")
    private String projectId;
    @Value("${spring.ai.vertexai.gemini.location:${GCP_LOCATION:us-central1}}")
    private String location;
    @Value("${pacs.ai.model.flash:gemini-1.5-flash}")
    private String flashModelName;
    @Value("${pacs.ai.model.pro:gemini-1.5-pro}")
    private String proModelName;

    /**
     * Instancia explicitamente o SDK da Vertex AI garantindo que project-id e location
     * não fiquem nulos durante a inicialização do Spring.
     */
    @Bean
    public VertexAI vertexAi() {
        return new VertexAI(projectId, location);
    }

    /**
     * Instancia o modelo base utilizando o bean VertexAI explicitado acima.
     */
    @Bean
    @Primary
    public VertexAiGeminiChatModel vertexAiGeminiChatModel(VertexAI vertexAi) {
        VertexAiGeminiChatOptions defaultOptions = VertexAiGeminiChatOptions.builder()
                .model(flashModelName)
                .temperature(0.2)
                .build();
        return new VertexAiGeminiChatModel(vertexAi, defaultOptions);
    }

    @Bean(name = "flashChatClient")
    public ChatClient flashChatClient(VertexAiGeminiChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultOptions(VertexAiGeminiChatOptions.builder()
                        .model(flashModelName)
                        .temperature(0.2)
                        .build())
                .build();
    }

    @Bean(name = "proChatClient")
    public ChatClient proChatClient(VertexAiGeminiChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultOptions(VertexAiGeminiChatOptions.builder()
                        .model(proModelName)
                        .temperature(0.2)
                        .build())
                .build();
    }
}
