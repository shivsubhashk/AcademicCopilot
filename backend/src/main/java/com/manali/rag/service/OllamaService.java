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

import java.util.HashMap;
import java.util.Map;

@Service
public class OllamaService {
    
    private static final Logger log = LoggerFactory.getLogger(OllamaService.class);
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private OllamaConfig ollamaConfig;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public String generateText(String prompt) {
        try {
            String url = ollamaConfig.getOllamaBaseUrl() + "/api/generate";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", ollamaConfig.getDefaultModel());
            requestBody.put("prompt", prompt);
            requestBody.put("stream", false);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            log.info("Calling Ollama API for text generation");
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                String generatedText = jsonNode.get("response").asText();
                log.info("Successfully generated text from Ollama");
                return generatedText.trim();
            } else {
                log.error("Failed to generate text from Ollama. Status: {}", response.getStatusCode());
                throw new RuntimeException("Failed to generate text from Ollama");
            }
        } catch (Exception e) {
            log.error("Error calling Ollama API", e);
            throw new RuntimeException("Error generating text: " + e.getMessage(), e);
        }
    }
    
    public String generateWithContext(String context, String prompt) {
        String fullPrompt = String.format(
            "Context from document:\n%s\n\nBased on the above context, %s",
            context,
            prompt
        );
        return generateText(fullPrompt);
    }
}

