package com.manali.rag.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class ChromaConfig {
    
    @Value("${chroma.base-url:http://localhost:8000}")
    private String chromaBaseUrl;
    
    @Value("${chroma.collection-name:document_embeddings}")
    private String collectionName;
    
    @Bean
    public RestTemplate chromaRestTemplate() {
        return new RestTemplate();
    }
    
    public String getChromaBaseUrl() {
        return chromaBaseUrl;
    }
    
    public String getCollectionName() {
        return collectionName;
    }
}

