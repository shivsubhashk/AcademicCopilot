package com.manali.rag.controller;

import com.manali.rag.model.Quiz;
import com.manali.rag.service.QuizService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quizzes")
@CrossOrigin(origins = "http://localhost:3000")
public class QuizController {
    
    private static final Logger log = LoggerFactory.getLogger(QuizController.class);
    
    @Autowired
    private QuizService quizService;
    
    @PostMapping("/generate")
    public ResponseEntity<?> generateQuiz(@RequestBody Map<String, Object> request) {
        try {
            Long documentId = Long.parseLong(request.get("documentId").toString());
            int numQuestions = request.containsKey("numQuestions") ? 
                Integer.parseInt(request.get("numQuestions").toString()) : 5;
            String difficulty = request.containsKey("difficulty") ? 
                request.get("difficulty").toString() : "medium";
            String quizType = request.containsKey("quizType") ? 
                request.get("quizType").toString() : "multiple-choice";
            
            Quiz quiz = quizService.generateQuiz(documentId, numQuestions, difficulty, quizType);
            return ResponseEntity.ok(quiz);
        } catch (Exception e) {
            log.error("Error generating quiz", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Failed to generate quiz: " + e.getMessage()));
        }
    }
    
    @GetMapping
    public ResponseEntity<List<Quiz>> getAllQuizzes() {
        try {
            List<Quiz> quizzes = quizService.getAllQuizzes();
            return ResponseEntity.ok(quizzes);
        } catch (Exception e) {
            log.error("Error getting quizzes", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Quiz> getQuizById(@PathVariable Long id) {
        try {
            Quiz quiz = quizService.getQuizById(id);
            return ResponseEntity.ok(quiz);
        } catch (Exception e) {
            log.error("Error getting quiz", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping("/{id}/submit")
    public ResponseEntity<?> submitQuiz(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, String> answers = (Map<String, String>) request.get("answers");
            
            Map<String, Object> result = quizService.submitQuiz(id, answers);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error submitting quiz", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Failed to submit quiz: " + e.getMessage()));
        }
    }
}

