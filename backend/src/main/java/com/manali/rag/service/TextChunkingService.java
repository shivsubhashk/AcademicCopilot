package com.manali.rag.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TextChunkingService {
    
    private static final Logger log = LoggerFactory.getLogger(TextChunkingService.class);
    
    @Value("${rag.chunk-size:1000}")
    private int chunkSize;
    
    @Value("${rag.chunk-overlap:200}")
    private int chunkOverlap;
    
    public List<String> chunkText(String text) {
        List<String> chunks = new ArrayList<>();
        
        if (text == null || text.trim().isEmpty()) {
            return chunks;
        }
        
        // Clean text
        text = text.replaceAll("\\s+", " ").trim();
        
        // Simple sentence-based chunking
        String[] sentences = text.split("(?<=[.!?])\\s+");
        
        StringBuilder currentChunk = new StringBuilder();
        int currentLength = 0;
        
        for (String sentence : sentences) {
            int sentenceLength = sentence.length();
            
            if (currentLength + sentenceLength > chunkSize && currentChunk.length() > 0) {
                // Save current chunk
                chunks.add(currentChunk.toString().trim());
                
                // Start new chunk with overlap
                String lastPart = getLastPart(currentChunk.toString(), chunkOverlap);
                currentChunk = new StringBuilder(lastPart);
                currentLength = lastPart.length();
            }
            
            if (currentChunk.length() > 0) {
                currentChunk.append(" ");
            }
            currentChunk.append(sentence);
            currentLength += sentenceLength + 1;
        }
        
        // Add remaining chunk
        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }
        
        log.info("Text chunked into {} chunks", chunks.size());
        
        return chunks;
    }
    
    private String getLastPart(String text, int length) {
        if (text.length() <= length) {
            return text;
        }
        return text.substring(text.length() - length);
    }
}

