package com.manali.rag.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.manali.rag.model.Document;
import com.manali.rag.model.DocumentChunk;
import com.manali.rag.model.Question;
import com.manali.rag.model.Quiz;
import com.manali.rag.repository.QuizRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class QuizService {
    
    private static final Logger log = LoggerFactory.getLogger(QuizService.class);
    
    @Autowired
    private QuizRepository quizRepository;
    
    @Autowired
    private DocumentService documentService;
    
    @Autowired
    private OllamaService ollamaService;
    
    @Autowired
    private EmbeddingService embeddingService;
    
    @Autowired
    private ChromaService chromaService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public Quiz generateQuiz(Long documentId, int numQuestions, String difficulty, String quizType) {
        Document document = documentService.getDocumentById(documentId);
        List<DocumentChunk> chunks = documentService.getDocumentChunks(documentId);
        
        if (chunks.isEmpty()) {
            throw new RuntimeException("Document has no chunks to generate quiz from");
        }
        
        // Select relevant chunks for quiz generation using semantic search
        List<DocumentChunk> selectedChunks = selectChunksForQuiz(chunks, numQuestions, documentId);
        
        // Create quiz first (without questions)
        Quiz quiz = new Quiz();
        quiz.setTitle("Quiz: " + document.getName());
        quiz.setDocumentId(documentId);
        quiz.setDifficulty(difficulty);
        quiz.setQuizType(quizType);
        quiz = quizRepository.save(quiz);
        
        // Generate questions and set quiz relationship
        List<Question> questions = new ArrayList<>();
        for (int i = 0; i < numQuestions && i < selectedChunks.size(); i++) {
            DocumentChunk chunk = selectedChunks.get(i);
            Question question = generateQuestion(chunk, difficulty, quizType, i + 1);
            if (question != null) {
                question.setQuiz(quiz); // Set quiz before adding to list
                questions.add(question);
            }
        }
        
        if (questions.isEmpty()) {
            // Delete the quiz if no questions were generated
            quizRepository.delete(quiz);
            throw new RuntimeException("Failed to generate any questions");
        }
        
        // Set questions on quiz and save
        quiz.setQuestions(questions);
        quiz = quizRepository.save(quiz);
        
        log.info("Generated quiz with {} questions from document {}", questions.size(), document.getName());
        
        return quiz;
    }
    
    private List<DocumentChunk> selectChunksForQuiz(List<DocumentChunk> chunks, int numQuestions, Long documentId) {
        // Use semantic search to find diverse, relevant chunks
        if (chunks.size() <= numQuestions) {
            return chunks;
        }
        
        // Try to use semantic search to get diverse chunks
        try {
            // Generate embedding for a general query about the document
            String query = "key concepts important information main points";
            float[] queryEmbedding = embeddingService.generateEmbedding(query);
            
            // Get top K chunks using vector similarity, filtered by documentId
            List<Map<String, Object>> similarChunks = chromaService.querySimilarChunks(
                queryEmbedding, 
                numQuestions * 2, // Get more than needed for diversity
                documentId // Filter by document ID
            );
            
            // Create a map of chunk IDs to chunks for fast lookup
            Map<Long, DocumentChunk> chunkMap = new HashMap<>();
            for (DocumentChunk chunk : chunks) {
                chunkMap.put(chunk.getId(), chunk);
            }
            
            // Filter and map to DocumentChunk objects
            List<DocumentChunk> selected = new ArrayList<>();
            Set<Long> usedChunkIds = new HashSet<>();
            
            for (Map<String, Object> result : similarChunks) {
                if (selected.size() >= numQuestions) break;
                
                Map<String, Object> metadata = (Map<String, Object>) result.get("metadata");
                if (metadata != null) {
                    Long chunkId = ((Number) metadata.get("chunk_id")).longValue();
                    if (!usedChunkIds.contains(chunkId)) {
                        DocumentChunk chunk = chunkMap.get(chunkId);
                        if (chunk != null) {
                            selected.add(chunk);
                            usedChunkIds.add(chunkId);
                        }
                    }
                }
            }
            
            // If we didn't get enough from semantic search, fill with evenly distributed chunks
            if (selected.size() < numQuestions) {
                int step = chunks.size() / (numQuestions - selected.size());
                for (int i = 0; selected.size() < numQuestions && i < chunks.size(); i += step) {
                    DocumentChunk chunk = chunks.get(i);
                    if (!usedChunkIds.contains(chunk.getId())) {
                        selected.add(chunk);
                        usedChunkIds.add(chunk.getId());
                    }
                }
            }
            
            return selected.subList(0, Math.min(numQuestions, selected.size()));
        } catch (Exception e) {
            log.warn("Semantic search failed, falling back to even distribution", e);
            // Fallback to even distribution
            List<DocumentChunk> selected = new ArrayList<>();
            int step = chunks.size() / numQuestions;
            for (int i = 0; i < numQuestions; i++) {
                int index = i * step;
                if (index < chunks.size()) {
                    selected.add(chunks.get(index));
                }
            }
            return selected;
        }
    }
    
    private Question generateQuestion(DocumentChunk chunk, String difficulty, String quizType, int questionNumber) {
        try {
            String context = chunk.getContent();
            String prompt = buildQuestionPrompt(quizType, difficulty, questionNumber);
            
            String response = ollamaService.generateWithContext(context, prompt);
            
            return parseQuestionResponse(response, quizType, questionNumber);
        } catch (Exception e) {
            log.error("Error generating question", e);
            return createFallbackQuestion(chunk, quizType, questionNumber);
        }
    }
    
    private String buildQuestionPrompt(String quizType, String difficulty, int questionNumber) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Generate a ").append(difficulty).append(" difficulty ");
        
        if ("multiple-choice".equals(quizType)) {
            prompt.append("multiple-choice question with 4 options (A, B, C, D). ");
            prompt.append("Format: QUESTION: [question text]\\nOPTIONS:\\nA. [option1]\\nB. [option2]\\nC. [option3]\\nD. [option4]\\nCORRECT: [letter]\\nEXPLANATION: [brief explanation]");
        } else if ("true-false".equals(quizType)) {
            prompt.append("true/false question. ");
            prompt.append("Format: QUESTION: [statement]\\nCORRECT: [true or false]\\nEXPLANATION: [brief explanation]");
        } else {
            prompt.append("short answer question. ");
            prompt.append("Format: QUESTION: [question text]\\nCORRECT: [expected answer]\\nEXPLANATION: [brief explanation]");
        }
        
        return prompt.toString();
    }
    
    private Question parseQuestionResponse(String response, String quizType, int questionNumber) {
        Question question = new Question();
        question.setType(quizType);
        
        try {
            // Parse the response
            String[] lines = response.split("\\n");
            String questionText = "";
            List<String> options = new ArrayList<>();
            String correctAnswer = "";
            String explanation = "";
            
            for (String line : lines) {
                if (line.startsWith("QUESTION:")) {
                    questionText = line.substring("QUESTION:".length()).trim();
                } else if (line.startsWith("OPTIONS:")) {
                    // Options will be on following lines
                } else if (line.matches("^[A-D]\\.\\s+.*")) {
                    options.add(line.substring(3).trim());
                } else if (line.startsWith("CORRECT:")) {
                    correctAnswer = line.substring("CORRECT:".length()).trim();
                } else if (line.startsWith("EXPLANATION:")) {
                    explanation = line.substring("EXPLANATION:".length()).trim();
                }
            }
            
            if (questionText.isEmpty()) {
                questionText = "Question " + questionNumber;
            }
            
            question.setQuestion(questionText);
            question.setCorrectAnswer(correctAnswer.isEmpty() ? "N/A" : correctAnswer);
            question.setExplanation(explanation);
            
            if (!options.isEmpty()) {
                question.setOptions(options);
            } else if ("multiple-choice".equals(quizType)) {
                // Fallback options
                question.setOptions(Arrays.asList("Option A", "Option B", "Option C", "Option D"));
            }
            
        } catch (Exception e) {
            log.warn("Failed to parse question response, using fallback", e);
            question.setQuestion("Question " + questionNumber);
            question.setCorrectAnswer("N/A");
            if ("multiple-choice".equals(quizType)) {
                question.setOptions(Arrays.asList("Option A", "Option B", "Option C", "Option D"));
            }
        }
        
        return question;
    }
    
    private Question createFallbackQuestion(DocumentChunk chunk, String quizType, int questionNumber) {
        Question question = new Question();
        question.setType(quizType);
        question.setQuestion("Question " + questionNumber + ": " + chunk.getContent().substring(0, Math.min(100, chunk.getContent().length())) + "...");
        question.setCorrectAnswer("N/A");
        
        if ("multiple-choice".equals(quizType)) {
            question.setOptions(Arrays.asList("Option A", "Option B", "Option C", "Option D"));
        }
        
        return question;
    }
    
    public List<Quiz> getAllQuizzes() {
        return quizRepository.findAll();
    }
    
    public Quiz getQuizById(Long id) {
        return quizRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Quiz not found"));
    }
    
    public Map<String, Object> submitQuiz(Long quizId, Map<String, String> answers) {
        Quiz quiz = getQuizById(quizId);
        
        int totalQuestions = quiz.getQuestions().size();
        int correctAnswers = 0;
        Map<String, Boolean> correctAnswersMap = new HashMap<>();
        
        for (Question question : quiz.getQuestions()) {
            String userAnswer = answers.getOrDefault(question.getId().toString(), "").trim();
            String correctAnswer = question.getCorrectAnswer().trim();
            
            boolean isCorrect = false;
            if ("multiple-choice".equals(question.getType())) {
                // For multiple choice, compare the selected option
                if (userAnswer.equalsIgnoreCase(correctAnswer) || 
                    (question.getOptions() != null && !question.getOptions().isEmpty() && 
                     userAnswer.equalsIgnoreCase(question.getOptions().get(0)))) {
                    isCorrect = true;
                }
            } else if ("true-false".equals(question.getType())) {
                isCorrect = userAnswer.equalsIgnoreCase(correctAnswer);
            } else {
                // For short answer, do simple comparison (could be improved with semantic similarity)
                isCorrect = userAnswer.equalsIgnoreCase(correctAnswer) ||
                           correctAnswer.toLowerCase().contains(userAnswer.toLowerCase()) ||
                           userAnswer.toLowerCase().contains(correctAnswer.toLowerCase());
            }
            
            if (isCorrect) {
                correctAnswers++;
            }
            
            correctAnswersMap.put(question.getId().toString(), isCorrect);
        }
        
        double percentage = (double) correctAnswers / totalQuestions * 100;
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalQuestions", totalQuestions);
        result.put("totalCorrect", correctAnswers);
        result.put("percentage", Math.round(percentage * 100.0) / 100.0);
        result.put("correctAnswers", correctAnswersMap);
        
        log.info("Quiz {} submitted: {}/{} correct ({}%)", quizId, correctAnswers, totalQuestions, percentage);
        
        return result;
    }
}

