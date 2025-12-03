package com.manali.rag.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class OllamaConfig {
    
    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;
    
    @Value("${ollama.model:llama2}")
    private String defaultModel;
    
    @Value("${ollama.embedding-model:llama2}")
    private String embeddingModel;
    
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
    
    public String getOllamaBaseUrl() {
        return ollamaBaseUrl;
    }
    
    public String getDefaultModel() {
        return defaultModel;
    }
    
    public String getEmbeddingModel() {
        return embeddingModel;
    }
}

