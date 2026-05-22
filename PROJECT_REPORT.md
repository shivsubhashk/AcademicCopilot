# Academic Copilot: A RAG-Based Educational Quiz Generation System

**Project Report**

---

## Executive Summary

Academic Copilot is a full-stack web application that leverages Retrieval-Augmented Generation (RAG) technology to transform educational documents into interactive learning tools. The system enables students and educators to upload academic documents, automatically generate quizzes of varying difficulty levels, create document summaries, and interact with documents through AI-powered chat. Built using modern technologies including Spring Boot, React, Ollama, and ChromaDB, the system demonstrates the practical application of RAG architecture in educational technology.

**Key Achievements:**
- Implemented end-to-end RAG pipeline with vector embeddings and semantic search
- Developed multi-format document processing (PDF, TXT, DOC, DOCX, MD)
- Created intelligent quiz generation with multiple question types and difficulty levels
- Built interactive UI for document management and quiz taking
- Integrated vector database for efficient semantic similarity search

---

## Table of Contents

1. [Introduction](#1-introduction)
2. [Problem Statement](#2-problem-statement)
3. [System Architecture](#3-system-architecture)
4. [Technical Implementation](#4-technical-implementation)
5. [Core Features](#5-core-features)
6. [Technologies and Tools](#6-technologies-and-tools)
7. [RAG Implementation Details](#7-rag-implementation-details)
8. [System Design](#8-system-design)
9. [Results and Functionality](#9-results-and-functionality)
10. [Challenges and Solutions](#10-challenges-and-solutions)
11. [Future Enhancements](#11-future-enhancements)
12. [Conclusion](#12-conclusion)
13. [References](#13-references)

---

## 1. Introduction

Educational technology has evolved significantly with the integration of artificial intelligence. One of the most promising applications is the use of AI to create personalized learning experiences from educational content. This project presents Academic Copilot, a system that utilizes Retrieval-Augmented Generation (RAG) to automatically process academic documents and generate various educational tools including quizzes, summaries, and interactive Q&A capabilities.

RAG combines the power of large language models (LLMs) with information retrieval systems, allowing AI to access and utilize specific document content rather than relying solely on pre-trained knowledge. This approach is particularly valuable in educational contexts where accuracy and context-specific information are crucial.

### 1.1 Motivation

Traditional quiz creation is time-consuming for educators and often lacks variety. Students also need better ways to interact with and understand their study materials. Academic Copilot addresses these challenges by:
- Automating quiz generation from any document
- Providing multiple question types and difficulty levels
- Enabling instant feedback and assessment
- Allowing natural language interaction with documents

---

## 2. Problem Statement

Educators face several challenges in creating effective learning assessments:
1. **Time Consumption**: Creating quizzes manually is labor-intensive
2. **Limited Variety**: Generating diverse questions is difficult
3. **Difficulty Levels**: Matching question difficulty to student needs is challenging
4. **Content Understanding**: Students struggle to extract key information from lengthy documents

Students face complementary challenges:
1. **Self-Assessment**: Limited tools for testing their understanding
2. **Content Summarization**: Difficulty in identifying key concepts
3. **Interactive Learning**: Lack of engaging ways to interact with study materials

Academic Copilot addresses these issues by providing an automated, AI-powered system that transforms static documents into interactive learning experiences.

---

## 3. System Architecture

The system follows a three-tier architecture pattern with clear separation of concerns:

### 3.1 Frontend Layer
- **Technology**: React 18.2 with Material-UI
- **Purpose**: User interface for document management, quiz generation, and quiz taking
- **Components**:
  - DocumentUpload: File upload interface
  - DocumentList: Display and manage uploaded documents
  - QuizGenerator: Configure and generate quizzes
  - QuizTaker: Interactive quiz interface
  - DocumentSummary: Generate and display summaries

### 3.2 Backend Layer
- **Technology**: Spring Boot 3.2.0 (Java 17)
- **Purpose**: RESTful API server handling business logic and data processing
- **Key Modules**:
  - Controllers: REST API endpoints
  - Services: Business logic (RAG implementation, quiz generation)
  - Repositories: Data access layer (JPA)
  - Models: Entity classes
  - Config: Configuration classes

### 3.3 Data and AI Services Layer
- **Vector Database**: ChromaDB (Port 8000) - Stores document embeddings
- **AI Service**: Ollama (Port 11434) - LLM for text generation and embeddings
- **Relational Database**: H2 (In-memory) - Stores documents, chunks, quizzes metadata

### 3.4 Architecture Diagram

```
┌─────────────────────────────────────────────────────────┐
│                    Frontend (React)                      │
│                  http://localhost:3000                   │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐│
│  │  Upload  │  │   Quiz   │  │   Take   │  │ Summary  ││
│  │Component │  │Generator │  │   Quiz   │  │Component ││
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘│
└──────────────────────┬──────────────────────────────────┘
                       │ HTTP/REST API
┌──────────────────────┴──────────────────────────────────┐
│              Backend (Spring Boot)                       │
│              http://localhost:8080                       │
│  ┌────────────────────────────────────────────────────┐ │
│  │              REST Controllers                      │ │
│  │  DocumentController | QuizController | Summary... │ │
│  └───────────────────┬────────────────────────────────┘ │
│                      │                                   │
│  ┌───────────────────┴────────────────────────────────┐ │
│  │                Service Layer                       │ │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐        │ │
│  │  │Document  │  │   Quiz   │  │  Embedding│        │ │
│  │  │ Service  │  │ Service  │  │  Service │        │ │
│  │  └────┬─────┘  └────┬─────┘  └────┬─────┘        │ │
│  │       │             │              │               │ │
│  │  ┌────┴─────────────┴──────────────┴─────┐        │ │
│  │  │         TextChunkingService            │        │ │
│  │  └───────────────────┬────────────────────┘        │ │
│  └──────────────────────┼─────────────────────────────┘ │
└─────────────────────────┼───────────────────────────────┘
                          │
        ┌─────────────────┼─────────────────┐
        │                 │                 │
┌───────┴──────┐  ┌──────┴──────┐  ┌──────┴──────┐
│   ChromaDB   │  │   Ollama    │  │     H2 DB   │
│  (Port 8000) │  │ (Port 11434)│  │  (In-memory)│
│              │  │             │  │             │
│  Vector DB   │  │  LLM +      │  │  Metadata   │
│  Embeddings  │  │ Embeddings  │  │  Storage    │
└──────────────┘  └─────────────┘  └─────────────┘
```

---

## 4. Technical Implementation

### 4.1 Document Processing Pipeline

1. **File Upload**
   - Accepts multiple formats: PDF, TXT, DOC, DOCX, MD
   - File size limit: 50MB
   - Files stored in `./uploads` directory

2. **Text Extraction**
   - Uses Apache Tika 2.9.1 for format-agnostic text extraction
   - Handles various document formats seamlessly

3. **Text Chunking**
   - Chunk size: 1000 characters (configurable)
   - Chunk overlap: 200 characters (for context preservation)
   - Creates sequential, overlapping chunks for comprehensive coverage

4. **Embedding Generation**
   - Uses Ollama's `nomic-embed-text` model
   - Converts each text chunk into high-dimensional vectors
   - Embeddings capture semantic meaning for similarity search

5. **Vector Storage**
   - Stores embeddings in ChromaDB collection
   - Associates each embedding with:
     - Document ID
     - Chunk ID
     - Original chunk text
     - Metadata

### 4.2 RAG Workflow

#### Quiz Generation Process:
1. **Query Formation**: Generate embedding for a query like "key concepts important information main points"
2. **Semantic Search**: Query ChromaDB to find top-K most relevant chunks using cosine similarity
3. **Chunk Selection**: Select diverse chunks (2× number of questions) for variety
4. **Context Building**: Combine selected chunks into context
5. **Prompt Engineering**: Create prompt with context, difficulty level, question type, and count
6. **Question Generation**: Use Ollama LLM (llama3) to generate questions
7. **Question Parsing**: Extract questions, options, and correct answers from LLM response
8. **Storage**: Save quiz with questions and answers to H2 database

#### Chat/Document Q&A Process:
1. **Question Embedding**: Convert user question to vector embedding
2. **Relevance Search**: Find top-3 most semantically similar chunks
3. **Context Assembly**: Build context from relevant chunks
4. **Answer Generation**: Use RAG prompt to generate context-aware answer
5. **Response**: Return answer based on document content

---

## 5. Core Features

### 5.1 Document Management
- **Multi-format Support**: PDF, TXT, DOC, DOCX, MD files
- **Document Listing**: View all uploaded documents
- **Document Deletion**: Remove documents and associated data
- **Processing Status**: Real-time feedback on document processing

### 5.2 Quiz Generation
- **Question Count**: Generate 1-20 questions per quiz
- **Difficulty Levels**:
  - Easy: Basic recall and understanding
  - Medium: Application and analysis
  - Hard: Synthesis and evaluation
- **Question Types**:
  - Multiple Choice: 4 options, single correct answer
  - True/False: Binary questions
  - Short Answer: Open-ended questions

### 5.3 Quiz Taking
- **Interactive Interface**: User-friendly quiz interface
- **Real-time Scoring**: Instant feedback upon submission
- **Answer Review**: See correct/incorrect answers
- **Score Calculation**: Automatic percentage calculation

### 5.4 Document Summarization
- **Summary Types**:
  - Brief: 2-3 sentence summary
  - Comprehensive: Standard paragraph summary
  - Detailed: 5-7 paragraph detailed summary
  - Bullet Points: Structured list format

### 5.5 Document Chat
- **Natural Language Queries**: Ask questions in plain English
- **Context-Aware Answers**: Responses based on document content
- **Semantic Search**: Uses vector similarity to find relevant sections

---

## 6. Technologies and Tools

### 6.1 Frontend Stack
| Technology | Version | Purpose |
|------------|---------|---------|
| React | 18.2.0 | UI framework |
| Material-UI | 5.14.20 | Component library |
| Axios | 1.6.0 | HTTP client |
| React Router | 6.20.0 | Navigation |

### 6.2 Backend Stack
| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17 | Programming language |
| Spring Boot | 3.2.0 | Application framework |
| Spring Data JPA | 3.2.0 | Data persistence |
| H2 Database | - | In-memory database |
| Apache Tika | 2.9.1 | Document text extraction |
| Maven | 3.6+ | Build tool |

### 6.3 AI and Vector Database
| Technology | Purpose |
|------------|---------|
| Ollama | Local LLM server for text generation |
| llama3 | Language model for question/answer generation |
| nomic-embed-text | Embedding model for vector generation |
| ChromaDB | Vector database for semantic search |

### 6.4 Development Tools
- Docker: Container orchestration for ChromaDB
- Git: Version control
- Node.js & npm: Frontend package management

---

## 7. RAG Implementation Details

### 7.1 Retrieval-Augmented Generation Explained

RAG combines two key components:

1. **Retrieval Component**: 
   - Vector embeddings enable semantic search
   - Finds relevant document chunks based on meaning, not just keywords
   - Uses cosine similarity to rank chunk relevance

2. **Generation Component**:
   - Large Language Model (LLM) generates responses
   - Context from retrieved chunks guides generation
   - Ensures responses are grounded in actual document content

### 7.2 Why RAG?

**Advantages:**
- **Accuracy**: Answers based on actual document content
- **Up-to-date**: Uses latest uploaded documents
- **Contextual**: Understands document-specific context
- **No Hallucination**: Reduces made-up information
- **Transparency**: Can trace answers to source chunks

**Comparison with Pure LLM:**
- Pure LLM: Relies on training data, may be outdated or incorrect
- RAG: Always uses current document content, more reliable

### 7.3 Technical Details

#### Embedding Generation:
```java
// Each text chunk is converted to a 768-dimensional vector
float[] embedding = embeddingService.generateEmbedding(chunkText);
// Embedding captures semantic meaning for similarity comparison
```

#### Semantic Search:
```java
// Query vector compared with all document chunk vectors
List<Map<String, Object>> similarChunks = chromaService.querySimilarChunks(
    queryEmbedding, 
    topK, 
    documentId
);
// Returns chunks ranked by semantic similarity
```

#### Context Building:
- Selected chunks combined to form context window
- Context sent to LLM with specific prompt
- LLM generates questions/answers using provided context

---

## 8. System Design

### 8.1 Database Schema

#### Document Entity
- `id`: Primary key
- `name`: Document name
- `fileName`: Original filename
- `content`: Extracted text content
- `uploadDate`: Timestamp

#### DocumentChunk Entity
- `id`: Primary key
- `document`: Foreign key to Document
- `content`: Chunk text
- `chunkIndex`: Position in document
- `embeddingId`: Reference to ChromaDB embedding

#### Quiz Entity
- `id`: Primary key
- `document`: Foreign key to Document
- `numQuestions`: Question count
- `difficulty`: Easy/Medium/Hard
- `quizType`: Multiple choice/True-False/Short answer
- `createdDate`: Timestamp

#### Question Entity
- `id`: Primary key
- `quiz`: Foreign key to Quiz
- `questionText`: Question content
- `options`: JSON array of answer options
- `correctAnswer`: Correct answer
- `questionIndex`: Position in quiz

### 8.2 API Endpoints

#### Document Endpoints
- `POST /api/documents/upload` - Upload document
- `GET /api/documents` - List all documents
- `GET /api/documents/{id}` - Get document details
- `DELETE /api/documents/{id}` - Delete document

#### Quiz Endpoints
- `POST /api/quizzes/generate` - Generate quiz
- `GET /api/quizzes` - List all quizzes
- `GET /api/quizzes/{id}` - Get quiz details
- `POST /api/quizzes/{id}/submit` - Submit quiz answers

#### Summary Endpoints
- `POST /api/summaries/generate` - Generate summary
- `POST /api/summaries/chat` - Chat with document

### 8.3 Service Layer Architecture

**Service Responsibilities:**

1. **DocumentService**: 
   - File upload handling
   - Text extraction coordination
   - Chunk creation and storage

2. **EmbeddingService**:
   - Interface with Ollama embedding API
   - Convert text to vectors

3. **ChromaService**:
   - ChromaDB collection management
   - Vector storage and retrieval
   - Similarity search queries

4. **TextChunkingService**:
   - Text splitting with overlap
   - Chunk indexing and metadata

5. **QuizService**:
   - Chunk selection for diversity
   - Prompt engineering
   - Question parsing and validation

6. **ChatService**:
   - Question processing
   - Context retrieval
   - Answer generation

---

## 9. Results and Functionality

### 9.1 System Capabilities Demonstrated

✅ **Multi-format Document Processing**
- Successfully extracts text from PDF, DOC, DOCX, TXT, and MD files
- Handles various document structures and layouts

✅ **Intelligent Quiz Generation**
- Generates contextually relevant questions from document content
- Supports multiple question types and difficulty levels
- Creates diverse question sets covering different document sections

✅ **Semantic Search**
- Accurately retrieves relevant document sections for queries
- Understands semantic meaning, not just keyword matching

✅ **Interactive Learning**
- Provides instant feedback on quiz performance
- Enables natural language interaction with documents

### 9.2 Use Case Examples

**Scenario 1: Professor Uploads Lecture Notes**
1. Upload PDF lecture notes
2. System processes and creates embeddings
3. Generate 10 medium-difficulty multiple-choice questions
4. Share quiz with students for practice

**Scenario 2: Student Studies Research Paper**
1. Upload research paper
2. Generate comprehensive summary
3. Use chat feature to ask specific questions
4. Generate hard-level quiz for self-assessment

**Scenario 3: Educator Creates Assessment**
1. Upload textbook chapter
2. Generate 20 mixed-type questions (multiple choice + short answer)
3. Adjust difficulty based on student level
4. Export or use quiz directly in application

---

## 10. Challenges and Solutions

### 10.1 Challenge: Document Format Diversity
**Problem**: Supporting multiple file formats requires different parsing strategies.

**Solution**: Integrated Apache Tika, which provides unified interface for various formats. Handles PDF, DOCX, and plain text seamlessly.

### 10.2 Challenge: Chunk Selection for Quiz Diversity
**Problem**: Selecting chunks randomly might miss important topics or create repetitive questions.

**Solution**: Implemented semantic search with diversity filtering. Queries ChromaDB for top-K relevant chunks, ensuring coverage of different document sections.

### 10.3 Challenge: LLM Response Parsing
**Problem**: LLM-generated questions come in unstructured text format.

**Solution**: Developed structured prompt templates that guide LLM to produce parseable output. Implemented robust parsing logic with fallback mechanisms.

### 10.4 Challenge: Vector Database Integration
**Problem**: ChromaDB integration requires REST API calls and proper data structure management.

**Solution**: Created ChromaService abstraction layer. Handles collection creation, embedding storage, and query operations with proper error handling.

### 10.5 Challenge: Performance Optimization
**Problem**: Generating embeddings for large documents can be slow.

**Solution**: 
- Used efficient embedding model (nomic-embed-text)
- Implemented chunk-based processing (can process chunks in parallel)
- ChromaDB provides fast similarity search once embeddings are stored

---

## 11. Future Enhancements

### 11.1 Planned Features

1. **Multi-Document Support**
   - Generate quizzes from multiple documents
   - Cross-document question generation

2. **Advanced Analytics**
   - Quiz performance tracking
   - Student progress monitoring
   - Question difficulty analysis

3. **Export Capabilities**
   - Export quizzes to PDF
   - Export summaries to various formats
   - Bulk quiz generation

4. **Enhanced RAG Features**
   - Hybrid search (semantic + keyword)
   - Query-specific chunk selection
   - Re-ranking of retrieved chunks

5. **User Management**
   - Student/teacher accounts
   - Personalized dashboards
   - Progress tracking

6. **Image Support**
   - Process images in documents
   - OCR for scanned documents
   - Image-based questions

### 11.2 Technical Improvements

- **Caching**: Embedding cache for faster reprocessing
- **Batch Processing**: Parallel document processing
- **Model Optimization**: Support for faster/smaller models
- **Database Migration**: Move from H2 to PostgreSQL for production

---

## 12. Conclusion

Academic Copilot successfully demonstrates the practical application of Retrieval-Augmented Generation (RAG) technology in educational contexts. The system addresses real-world challenges faced by educators and students by automating quiz generation, enabling interactive document exploration, and providing intelligent summarization capabilities.

### 12.1 Key Achievements

1. **Complete RAG Pipeline**: Successfully implemented end-to-end RAG system with vector embeddings and semantic search
2. **Production-Ready Architecture**: Well-structured, scalable system using industry-standard technologies
3. **User-Friendly Interface**: Intuitive React frontend for seamless user experience
4. **Flexible Configuration**: Configurable parameters for different use cases

### 12.2 Learning Outcomes

Through this project, we gained expertise in:
- RAG architecture and implementation
- Vector databases and semantic search
- LLM integration and prompt engineering
- Full-stack development (Spring Boot + React)
- Document processing and text analysis
- RESTful API design

### 12.3 Impact

This system has the potential to:
- Save educators significant time in quiz creation
- Enhance student learning through interactive tools
- Improve assessment quality through AI-generated questions
- Enable personalized learning experiences

The project demonstrates how modern AI technologies can be effectively integrated into educational tools to create meaningful learning experiences.

---

## 13. References

1. Lewis, P., et al. (2020). "Retrieval-Augmented Generation for Knowledge-Intensive NLP Tasks." *Advances in Neural Information Processing Systems*, 33.

2. Spring Boot Documentation. (2023). *Spring Boot Reference Documentation*. https://spring.io/projects/spring-boot

3. React Documentation. (2023). *React - A JavaScript Library for Building User Interfaces*. https://react.dev

4. Chroma Documentation. (2023). *Chroma - The AI Native Open-Source Vector Database*. https://docs.trychroma.com

5. Ollama Documentation. (2023). *Ollama - Run LLMs Locally*. https://ollama.ai

6. Apache Tika. (2023). *Apache Tika - Content Analysis Toolkit*. https://tika.apache.org

7. Material-UI Documentation. (2023). *Material-UI - React Components*. https://mui.com

---

## Appendix A: Installation and Setup

Refer to `README.md` and `QUICK_START.md` for detailed setup instructions.

**Quick Start Summary:**
1. Install prerequisites (Java 17+, Node.js, Docker, Ollama)
2. Start ChromaDB: `docker-compose up -d`
3. Start Ollama and pull models: `ollama pull llama3 nomic-embed-text`
4. Start backend: `mvn spring-boot:run`
5. Start frontend: `npm start`

---

## Appendix B: Configuration Details

### Key Configuration Parameters

```properties
# Ollama Configuration
ollama.base-url=http://localhost:11434
ollama.model=llama3
ollama.embedding-model=nomic-embed-text

# Chroma Configuration
chroma.base-url=http://localhost:8000
chroma.collection-name=document_embeddings

# RAG Configuration
rag.chunk-size=1000
rag.chunk-overlap=200
```

### Default Settings
- Chunk size: 1000 characters (balance between context and granularity)
- Chunk overlap: 200 characters (ensures context preservation)
- Top-K for retrieval: 3 chunks for chat, 2× questions for quiz generation
- Maximum file size: 50MB

---

**Project Repository**: AcademicCopilot  
**Technologies**: Spring Boot, React, Ollama, ChromaDB, RAG  
**Date**: 2024

---

*This report documents the complete implementation and design of the Academic Copilot system, demonstrating the application of RAG technology in educational contexts.*


