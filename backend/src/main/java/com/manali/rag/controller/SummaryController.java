package com.manali.rag.controller;

import com.manali.rag.service.SummaryService;
import com.manali.rag.service.ChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/summaries")
@CrossOrigin(origins = "http://localhost:3000")
public class SummaryController {
    
    private static final Logger log = LoggerFactory.getLogger(SummaryController.class);
    
    @Autowired
    private SummaryService summaryService;
    
    @Autowired
    private ChatService chatService;
    
    @PostMapping("/generate")
    public ResponseEntity<?> generateSummary(@RequestBody Map<String, Object> request) {
        try {
            Long documentId = Long.parseLong(request.get("documentId").toString());
            String summaryType = request.containsKey("summaryType") ? 
                request.get("summaryType").toString() : "comprehensive";
            
            String summary = summaryService.generateSummary(documentId, summaryType);
            
            return ResponseEntity.ok(Map.of(
                "summary", summary,
                "documentId", documentId,
                "summaryType", summaryType
            ));
        } catch (Exception e) {
            log.error("Error generating summary", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Failed to generate summary: " + e.getMessage()));
        }
    }
    
    @PostMapping("/chat")
    public ResponseEntity<?> chatWithDocument(@RequestBody Map<String, Object> request) {
        try {
            Long documentId = Long.parseLong(request.get("documentId").toString());
            String question = request.get("question").toString();
            
            if (question == null || question.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Question cannot be empty"));
            }
            
            String answer = chatService.answerQuestion(documentId, question);
            
            return ResponseEntity.ok(Map.of(
                "answer", answer,
                "question", question,
                "documentId", documentId
            ));
        } catch (Exception e) {
            log.error("Error generating chat answer", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Failed to generate answer: " + e.getMessage()));
        }
    }
}

