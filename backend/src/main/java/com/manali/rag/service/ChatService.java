package com.manali.rag.service;

import com.manali.rag.model.Document;
import com.manali.rag.model.DocumentChunk;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {
    
    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    
    @Autowired
    private DocumentService documentService;
    
    @Autowired
    private EmbeddingService embeddingService;
    
    @Autowired
    private ChromaService chromaService;
    
    @Autowired
    private OllamaService ollamaService;
    
    public String answerQuestion(Long documentId, String question) {
        try {
            Document document = documentService.getDocumentById(documentId);
            
            // Generate embedding for the question
            float[] questionEmbedding = embeddingService.generateEmbedding(question);
            
            // Find relevant chunks using semantic search
            List<Map<String, Object>> similarChunks = chromaService.querySimilarChunks(
                questionEmbedding,
                3, // Get top 3 most relevant chunks
                documentId
            );
            
            // Build context from relevant chunks
            StringBuilder context = new StringBuilder();
            if (!similarChunks.isEmpty()) {
                for (Map<String, Object> result : similarChunks) {
                    String chunkText = (String) result.get("text");
                    if (chunkText != null) {
                        context.append(chunkText).append("\n\n");
                    }
                }
            } else {
                // Fallback: use first few chunks if semantic search fails
                log.warn("Semantic search returned no results, using fallback chunks");
                List<DocumentChunk> chunks = documentService.getDocumentChunks(documentId);
                int chunksToUse = Math.min(3, chunks.size());
                for (int i = 0; i < chunksToUse; i++) {
                    context.append(chunks.get(i).getContent()).append("\n\n");
                }
            }
            
            // Build prompt with context and question
            String prompt = buildChatPrompt(question, context.toString());
            
            // Generate answer using Ollama
            String answer = ollamaService.generateText(prompt);
            
            log.info("Generated answer for question on document ID: {}", documentId);
            return answer;
            
        } catch (Exception e) {
            log.error("Error generating answer for document ID: {}", documentId, e);
            throw new RuntimeException("Failed to generate answer: " + e.getMessage(), e);
        }
    }
    
    private String buildChatPrompt(String question, String context) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Based on the following document context, please answer the question.\n\n");
        prompt.append("Document Context:\n");
        prompt.append(context);
        prompt.append("\n\nQuestion: ");
        prompt.append(question);
        prompt.append("\n\nAnswer: ");
        return prompt.toString();
    }
}

