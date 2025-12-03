package com.manali.rag.service;

import com.manali.rag.model.Document;
import com.manali.rag.model.DocumentChunk;
import com.manali.rag.repository.DocumentChunkRepository;
import com.manali.rag.repository.DocumentRepository;
import org.apache.tika.Tika;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentService {
    
    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);
    
    @Autowired
    private DocumentRepository documentRepository;
    
    @Autowired
    private DocumentChunkRepository chunkRepository;
    
    @Autowired
    private TextChunkingService chunkingService;
    
    @Autowired
    private EmbeddingService embeddingService;
    
    @Autowired
    private ChromaService chromaService;
    
    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;
    
    private final Tika tika = new Tika();
    
    public Document uploadDocument(MultipartFile file, String name) throws IOException {
        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // Save file
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        // Extract text content
        String content = extractText(file);
        String fileType = tika.detect(file.getInputStream());
        
        // Create document entity
        Document document = new Document();
        document.setName(name);
        document.setFileName(file.getOriginalFilename());
        document.setFilePath(filePath.toString());
        document.setFileType(fileType);
        document.setContent(content);
        
        document = documentRepository.save(document);
        
        // Chunk the document
        List<String> chunks = chunkingService.chunkText(content);
        document.setChunkCount(chunks.size());
        
        // Save chunks
        List<DocumentChunk> documentChunks = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk chunk = new DocumentChunk();
            chunk.setDocumentId(document.getId());
            chunk.setContent(chunks.get(i));
            chunk.setChunkIndex(i);
            documentChunks.add(chunk);
        }
        documentChunks = chunkRepository.saveAll(documentChunks);
        
        // Generate embeddings and store in Chroma
        try {
            log.info("Generating embeddings for {} chunks", chunks.size());
            List<float[]> embeddings = embeddingService.generateEmbeddings(chunks);
            
            List<Long> chunkIds = new ArrayList<>();
            for (DocumentChunk chunk : documentChunks) {
                chunkIds.add(chunk.getId());
            }
            
            chromaService.addEmbeddings(document.getId(), chunkIds, chunks, embeddings);
            log.info("Stored embeddings in Chroma vector database");
        } catch (Exception e) {
            log.error("Failed to generate/store embeddings, continuing without vector search", e);
            // Continue without embeddings - system will still work but without semantic search
        }
        
        document = documentRepository.save(document);
        
        log.info("Document uploaded and processed: {} with {} chunks", document.getName(), chunks.size());
        
        return document;
    }
    
    private String extractText(MultipartFile file) throws IOException {
        try {
            return tika.parseToString(file.getInputStream());
        } catch (Exception e) {
            log.error("Error extracting text from file", e);
            return "";
        }
    }
    
    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }
    
    public Document getDocumentById(Long id) {
        return documentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Document not found"));
    }
    
    public void deleteDocument(Long id) {
        Document document = getDocumentById(id);
        
        // Delete embeddings from Chroma
        try {
            chromaService.deleteDocumentEmbeddings(id);
        } catch (Exception e) {
            log.warn("Failed to delete embeddings from Chroma", e);
        }
        
        // Delete file
        try {
            Files.deleteIfExists(Paths.get(document.getFilePath()));
        } catch (IOException e) {
            log.warn("Failed to delete file: {}", document.getFilePath(), e);
        }
        
        // Delete chunks
        chunkRepository.deleteAll(chunkRepository.findByDocumentId(id));
        
        // Delete document
        documentRepository.deleteById(id);
        
        log.info("Document deleted: {}", document.getName());
    }
    
    public List<DocumentChunk> getDocumentChunks(Long documentId) {
        return chunkRepository.findByDocumentId(documentId);
    }
}

