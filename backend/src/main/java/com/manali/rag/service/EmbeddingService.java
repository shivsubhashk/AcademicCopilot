package com.manali.rag.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.manali.rag.config.OllamaConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmbeddingService {
    
    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private OllamaConfig ollamaConfig;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public float[] generateEmbedding(String text) {
        try {
            String url = ollamaConfig.getOllamaBaseUrl() + "/api/embeddings";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", ollamaConfig.getEmbeddingModel());
            requestBody.put("prompt", text);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            log.debug("Generating embedding for text (length: {})", text.length());
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                JsonNode embeddingNode = jsonNode.get("embedding");
                
                if (embeddingNode != null && embeddingNode.isArray()) {
                    float[] embedding = new float[embeddingNode.size()];
                    for (int i = 0; i < embeddingNode.size(); i++) {
                        embedding[i] = embeddingNode.get(i).floatValue();
                    }
                    log.debug("Generated embedding with dimension: {}", embedding.length);
                    return embedding;
                }
            }
            
            log.error("Failed to generate embedding. Status: {}", response.getStatusCode());
            throw new RuntimeException("Failed to generate embedding");
        } catch (Exception e) {
            log.error("Error generating embedding", e);
            throw new RuntimeException("Error generating embedding: " + e.getMessage(), e);
        }
    }
    
    public List<float[]> generateEmbeddings(List<String> texts) {
        List<float[]> embeddings = new ArrayList<>();
        for (String text : texts) {
            embeddings.add(generateEmbedding(text));
        }
        return embeddings;
    }
}

