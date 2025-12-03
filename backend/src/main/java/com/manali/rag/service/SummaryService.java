package com.manali.rag.service;

import com.manali.rag.model.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SummaryService {
    
    private static final Logger log = LoggerFactory.getLogger(SummaryService.class);
    
    @Autowired
    private DocumentService documentService;
    
    @Autowired
    private OllamaService ollamaService;
    
    public String generateSummary(Long documentId, String summaryType) {
        Document document = documentService.getDocumentById(documentId);
        String content = document.getContent();
        
        if (content == null || content.trim().isEmpty()) {
            throw new RuntimeException("Document content is empty");
        }
        
        // Limit content length to avoid token limits (keep first 8000 characters)
        String contentToSummarize = content.length() > 8000 
            ? content.substring(0, 8000) + "..."
            : content;
        
        String prompt = buildSummaryPrompt(summaryType, contentToSummarize);
        
        try {
            String summary = ollamaService.generateText(prompt);
            log.info("Generated {} summary for document ID: {}", summaryType, documentId);
            return summary;
        } catch (Exception e) {
            log.error("Error generating summary for document ID: {}", documentId, e);
            throw new RuntimeException("Failed to generate summary: " + e.getMessage(), e);
        }
    }
    
    private String buildSummaryPrompt(String summaryType, String content) {
        StringBuilder prompt = new StringBuilder();
        
        switch (summaryType.toLowerCase()) {
            case "brief":
                prompt.append("Provide a brief summary (2-3 sentences) of the following document:\n\n");
                break;
            case "detailed":
                prompt.append("Provide a detailed summary (5-7 paragraphs) of the following document. Include key points, main ideas, and important details:\n\n");
                break;
            case "bullet":
                prompt.append("Provide a bullet-point summary of the following document. List the main points and key information:\n\n");
                break;
            default:
                prompt.append("Provide a comprehensive summary of the following document:\n\n");
        }
        
        prompt.append(content);
        prompt.append("\n\nSummary:");
        
        return prompt.toString();
    }
}

