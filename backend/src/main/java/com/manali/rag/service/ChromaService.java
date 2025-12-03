package com.manali.rag.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.manali.rag.config.ChromaConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class ChromaService {
    
    private static final Logger log = LoggerFactory.getLogger(ChromaService.class);
    
    @Autowired
    private RestTemplate chromaRestTemplate;
    
    @Autowired
    private ChromaConfig chromaConfig;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    private boolean collectionInitialized = false;
    
    public void initializeCollection() {
        if (collectionInitialized) {
            return;
        }
        
        try {
            // Check if collection exists
            String checkUrl = chromaConfig.getChromaBaseUrl() + "/api/v1/collections/" + chromaConfig.getCollectionName();
            ResponseEntity<String> checkResponse = chromaRestTemplate.getForEntity(checkUrl, String.class);
            
            if (checkResponse.getStatusCode().is2xxSuccessful()) {
                log.info("Chroma collection '{}' already exists", chromaConfig.getCollectionName());
                collectionInitialized = true;
                return;
            }
        } catch (Exception e) {
            log.debug("Collection does not exist, will create it");
        }
        
        // Create collection
        try {
            String createUrl = chromaConfig.getChromaBaseUrl() + "/api/v1/collections";
            
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("name", chromaConfig.getCollectionName());
            requestBody.put("metadata", objectMapper.createObjectNode());
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> request = new HttpEntity<>(requestBody.toString(), headers);
            
            ResponseEntity<String> response = chromaRestTemplate.postForEntity(createUrl, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Created Chroma collection: {}", chromaConfig.getCollectionName());
                collectionInitialized = true;
            } else {
                log.warn("Failed to create collection, may already exist");
                collectionInitialized = true; // Assume it exists
            }
        } catch (Exception e) {
            log.warn("Error creating collection (may already exist): {}", e.getMessage());
            collectionInitialized = true; // Assume it exists and continue
        }
    }
    
    public void addEmbeddings(Long documentId, List<Long> chunkIds, List<String> texts, List<float[]> embeddings) {
        initializeCollection();
        
        try {
            String url = chromaConfig.getChromaBaseUrl() + "/api/v1/collections/" + chromaConfig.getCollectionName() + "/add";
            
            ObjectNode requestBody = objectMapper.createObjectNode();
            
            // IDs
            ArrayNode idsArray = objectMapper.createArrayNode();
            for (int i = 0; i < chunkIds.size(); i++) {
                idsArray.add(documentId + "_" + chunkIds.get(i));
            }
            requestBody.set("ids", idsArray);
            
            // Embeddings
            ArrayNode embeddingsArray = objectMapper.createArrayNode();
            for (float[] embedding : embeddings) {
                ArrayNode embeddingArray = objectMapper.createArrayNode();
                for (float value : embedding) {
                    embeddingArray.add(value);
                }
                embeddingsArray.add(embeddingArray);
            }
            requestBody.set("embeddings", embeddingsArray);
            
            // Documents (texts)
            ArrayNode documentsArray = objectMapper.createArrayNode();
            for (String text : texts) {
                documentsArray.add(text);
            }
            requestBody.set("documents", documentsArray);
            
            // Metadata
            ArrayNode metadatasArray = objectMapper.createArrayNode();
            for (int i = 0; i < chunkIds.size(); i++) {
                ObjectNode metadata = objectMapper.createObjectNode();
                metadata.put("document_id", documentId);
                metadata.put("chunk_id", chunkIds.get(i));
                metadatasArray.add(metadata);
            }
            requestBody.set("metadatas", metadatasArray);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> request = new HttpEntity<>(requestBody.toString(), headers);
            
            ResponseEntity<String> response = chromaRestTemplate.postForEntity(url, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Added {} embeddings to Chroma for document {}", embeddings.size(), documentId);
            } else {
                log.error("Failed to add embeddings. Status: {}", response.getStatusCode());
                throw new RuntimeException("Failed to add embeddings to Chroma");
            }
        } catch (Exception e) {
            log.error("Error adding embeddings to Chroma", e);
            throw new RuntimeException("Error adding embeddings: " + e.getMessage(), e);
        }
    }
    
    public List<Map<String, Object>> querySimilarChunks(float[] queryEmbedding, int topK, Long documentId) {
        initializeCollection();
        
        try {
            String url = chromaConfig.getChromaBaseUrl() + "/api/v1/collections/" + chromaConfig.getCollectionName() + "/query";
            
            ObjectNode requestBody = objectMapper.createObjectNode();
            
            // Query embeddings
            ArrayNode queryEmbeddingsArray = objectMapper.createArrayNode();
            ArrayNode embeddingArray = objectMapper.createArrayNode();
            for (float value : queryEmbedding) {
                embeddingArray.add(value);
            }
            queryEmbeddingsArray.add(embeddingArray);
            requestBody.set("query_embeddings", queryEmbeddingsArray);
            
            requestBody.put("n_results", topK);
            
            // Filter by document ID if provided
            if (documentId != null) {
                ObjectNode whereClause = objectMapper.createObjectNode();
                whereClause.put("document_id", documentId);
                requestBody.set("where", whereClause);
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> request = new HttpEntity<>(requestBody.toString(), headers);
            
            ResponseEntity<String> response = chromaRestTemplate.postForEntity(url, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                
                List<Map<String, Object>> results = new ArrayList<>();
                
                JsonNode idsNode = jsonNode.get("ids");
                JsonNode distancesNode = jsonNode.get("distances");
                JsonNode documentsNode = jsonNode.get("documents");
                JsonNode metadatasNode = jsonNode.get("metadatas");
                
                if (idsNode != null && idsNode.isArray() && idsNode.size() > 0) {
                    JsonNode firstResultIds = idsNode.get(0);
                    JsonNode firstResultDistances = distancesNode != null ? distancesNode.get(0) : null;
                    JsonNode firstResultDocuments = documentsNode != null ? documentsNode.get(0) : null;
                    JsonNode firstResultMetadatas = metadatasNode != null ? metadatasNode.get(0) : null;
                    
                    for (int i = 0; i < firstResultIds.size(); i++) {
                        Map<String, Object> result = new HashMap<>();
                        result.put("id", firstResultIds.get(i).asText());
                        result.put("distance", firstResultDistances != null ? firstResultDistances.get(i).asDouble() : 0.0);
                        result.put("text", firstResultDocuments != null ? firstResultDocuments.get(i).asText() : "");
                        
                        if (firstResultMetadatas != null && firstResultMetadatas.get(i) != null) {
                            JsonNode metadata = firstResultMetadatas.get(i);
                            Map<String, Object> metadataMap = new HashMap<>();
                            if (metadata.has("document_id")) {
                                metadataMap.put("document_id", metadata.get("document_id").asLong());
                            }
                            if (metadata.has("chunk_id")) {
                                metadataMap.put("chunk_id", metadata.get("chunk_id").asLong());
                            }
                            result.put("metadata", metadataMap);
                        }
                        
                        results.add(result);
                    }
                }
                
                log.info("Found {} similar chunks", results.size());
                return results;
            } else {
                log.error("Failed to query Chroma. Status: {}", response.getStatusCode());
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("Error querying Chroma", e);
            return new ArrayList<>();
        }
    }
    
    public void deleteDocumentEmbeddings(Long documentId) {
        try {
            String url = chromaConfig.getChromaBaseUrl() + "/api/v1/collections/" + chromaConfig.getCollectionName() + "/delete";
            
            ObjectNode requestBody = objectMapper.createObjectNode();
            
            ObjectNode whereClause = objectMapper.createObjectNode();
            whereClause.put("document_id", documentId);
            requestBody.set("where", whereClause);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> request = new HttpEntity<>(requestBody.toString(), headers);
            
            chromaRestTemplate.postForEntity(url, request, String.class);
            
            log.info("Deleted embeddings for document {}", documentId);
        } catch (Exception e) {
            log.warn("Error deleting embeddings for document {}: {}", documentId, e.getMessage());
        }
    }
}

