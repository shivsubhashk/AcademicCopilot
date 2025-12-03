# Academic Copilot

A full-stack application that uses Retrieval-Augmented Generation (RAG) to help students and educators generate quizzes, summaries, and chat with their documents. The system uses Ollama for AI-powered document understanding and quiz generation.

## Architecture

- **Frontend**: React application with Material-UI for document upload, quiz generation, and quiz taking
- **Backend**: Java Spring Boot REST API (port 8080) handling document processing, RAG implementation, and quiz management
- **AI Service**: Ollama (running on port 11434) for RAG-based quiz generation

## Features

1. **Document Upload**: Upload PDF, TXT, DOC, DOCX, or MD files
2. **Document Processing**: Automatic text extraction and chunking for RAG
3. **Quiz Generation**: Generate quizzes from documents using RAG with Ollama
4. **Quiz Types**: Multiple choice, True/False, and Short answer questions
5. **Quiz Testing**: Take quizzes and get instant feedback with scoring
6. **Difficulty Levels**: Easy, Medium, and Hard quiz difficulties
7. **Document Summaries**: Generate AI-powered summaries (Brief, Comprehensive, Detailed, Bullet Points)
8. **Document Chat**: Ask questions about your documents and get AI-powered answers based on document content

## Prerequisites

1. **Java 17+** - Required for Spring Boot backend
2. **Node.js 16+ and npm** - Required for React frontend
3. **Maven 3.6+** - Required for building the backend
4. **Ollama** - Must be installed and running locally
5. **Docker** (optional) - For running Chroma vector database, or install Chroma directly

### Installing Ollama

```bash
# macOS
brew install ollama

# Or download from https://ollama.ai
```

### Starting Ollama

```bash
# Start Ollama service
ollama serve

# Pull models (in a separate terminal)
ollama pull llama2
ollama pull nomic-embed-text  # For embeddings
```

### Starting Chroma Vector Database

**Option 1: Using Docker (Recommended)**

```bash
cd backend
docker-compose up -d
```

**Option 2: Install Chroma directly**

```bash
pip install chromadb
chroma run --path ./chroma_db --port 8000
```

Chroma will be available at `http://localhost:8000`

## Setup Instructions

### 1. Backend Setup

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 2. Frontend Setup

```bash
cd frontend
npm install
npm start
```

The frontend will start on `http://localhost:3000`

### 3. Start Chroma Vector Database

```bash
# Using Docker (recommended)
cd backend
docker-compose up -d

# Or install and run Chroma directly
pip install chromadb
chroma run --path ./chroma_db --port 8000
```

### 4. Configure Ollama and Chroma

Ensure Ollama is running and you have models available:

```bash
# Check if Ollama is running
curl http://localhost:11434/api/tags

# Pull models if needed
ollama pull llama2
ollama pull nomic-embed-text  # For fast embeddings
```

Check Chroma is running:
```bash
curl http://localhost:8000/api/v1/heartbeat
```

You can change the configuration in `backend/src/main/resources/application.properties`:

```properties
ollama.model=llama2
ollama.embedding-model=nomic-embed-text
chroma.base-url=http://localhost:8000
```

## Usage

### 1. Upload Documents

1. Open the application at `http://localhost:3000`
2. Go to the "Upload" tab
3. Enter a name for your document
4. Select a file (PDF, TXT, DOC, DOCX, or MD)
5. Click "Upload Document"
6. The document will be processed and chunked for RAG

### 2. Generate Quiz

1. Go to the "Generate Quiz" tab
2. Select a document from the dropdown
3. Choose:
   - Number of questions (1-20)
   - Difficulty level (Easy, Medium, Hard)
   - Quiz type (Multiple Choice, True/False, Short Answer)
4. Click "Generate Quiz"
5. The system will use RAG to generate questions from the document

### 3. Take Quiz

1. Go to the "Take Quiz" tab
2. Select a quiz from the dropdown
3. Answer all questions
4. Click "Submit Quiz" to see your score and feedback

### 4. Generate Summary

1. Go to the "Summary" tab
2. Select a document from the dropdown
3. Choose a summary type:
   - **Brief**: 2-3 sentences
   - **Comprehensive**: Standard summary
   - **Detailed**: 5-7 paragraphs
   - **Bullet Points**: List format
4. Click "Generate Summary"
5. Copy the summary to clipboard if needed

### 5. Chat with Document

1. Go to the "Summary" tab
2. Select a document from the dropdown
3. Scroll down to the "Chat with Document" section
4. Type your question in the chat input
5. Press Enter or click "Send"
6. Get AI-powered answers based on the document content
2. Select a generated quiz
3. Answer all questions
4. Click "Submit Quiz"
5. View your score and see which answers were correct/incorrect

## API Endpoints

### Documents API (http://localhost:8080/api/documents)

- `POST /api/documents/upload` - Upload a document
  - Form data: `file` (MultipartFile), `name` (String)
- `GET /api/documents` - Get all documents
- `GET /api/documents/{id}` - Get document by ID
- `DELETE /api/documents/{id}` - Delete a document

### Summaries API (http://localhost:8080/api/summaries)

- `POST /api/summaries/generate` - Generate a summary for a document
  ```json
  {
    "documentId": 1,
    "summaryType": "comprehensive"
  }
  ```
  Summary types: `brief`, `comprehensive`, `detailed`, `bullet`

- `POST /api/summaries/chat` - Chat with a document (Q&A)
  ```json
  {
    "documentId": 1,
    "question": "What is the main topic of this document?"
  }
  ```

### Quizzes API (http://localhost:8080/api/quizzes)

- `POST /api/quizzes/generate` - Generate a quiz from a document
  ```json
  {
    "documentId": 1,
    "numQuestions": 5,
    "difficulty": "medium",
    "quizType": "multiple-choice"
  }
  ```
- `GET /api/quizzes` - Get all quizzes
- `GET /api/quizzes/{id}` - Get quiz by ID
- `POST /api/quizzes/{id}/submit` - Submit quiz answers
  ```json
  {
    "answers": {
      "1": "A",
      "2": "true",
      "3": "Answer text"
    }
  }
  ```

## Configuration

### Backend Configuration

Edit `backend/src/main/resources/application.properties`:

```properties
# Ollama Configuration
ollama.base-url=http://localhost:11434
ollama.model=llama2
ollama.embedding-model=llama2

# RAG Configuration
rag.chunk-size=1000
rag.chunk-overlap=200

# File Upload
spring.servlet.multipart.max-file-size=50MB
file.upload-dir=./uploads
```

## Project Structure

```
ManaliProject/
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   │   ├── DocumentUpload.js
│   │   │   ├── DocumentList.js
│   │   │   ├── QuizGenerator.js
│   │   │   └── QuizTaker.js
│   │   ├── App.js
│   │   └── index.js
│   └── package.json
├── backend/
│   ├── src/main/java/com/manali/rag/
│   │   ├── controller/     # REST controllers
│   │   ├── service/        # Business logic (RAG, quiz generation)
│   │   ├── model/          # Entity models
│   │   ├── repository/    # Data repositories
│   │   └── config/         # Configuration classes
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
└── README.md
```

## How RAG Works

1. **Document Upload**: Documents are uploaded and stored
2. **Text Extraction**: Apache Tika extracts text from various file formats
3. **Chunking**: Text is split into smaller chunks (default 1000 characters with 200 overlap)
4. **Embedding Generation**: Each chunk is converted to a vector embedding using Ollama's embedding model
5. **Vector Storage**: Embeddings are stored in Chroma vector database for fast semantic search
6. **Quiz Generation**: 
   - Semantic search is used to find the most relevant and diverse chunks
   - Ollama is called with context from selected chunks to generate questions
   - Questions are parsed and stored with correct answers
7. **Quiz Taking**: Users answer questions and get scored based on correct answers

### Why Chroma?

- **Fast**: Optimized for low-latency similarity search
- **Lightweight**: Easy to run locally with Docker
- **Efficient**: Handles millions of vectors efficiently
- **Simple API**: Easy to integrate with REST API

## Troubleshooting

### Ollama Connection Issues

- Ensure Ollama is running: `curl http://localhost:11434/api/tags`
- Check if the model is available: `ollama list`
- Verify the base URL in `application.properties`

### Document Processing Issues

- Check file size limits (default: 50MB)
- Ensure file format is supported (PDF, TXT, DOC, DOCX, MD)
- Check backend logs for extraction errors

### Quiz Generation Issues

- Ensure document has been processed and chunked
- Check Ollama is responding correctly
- Verify model is available: `ollama list`
- Ensure Chroma is running: `curl http://localhost:8000/api/v1/heartbeat`
- Check embeddings model is available: `ollama list | grep embed`

### Chroma Connection Issues

- Ensure Chroma is running: `docker ps | grep chroma` or check `http://localhost:8000`
- If using Docker, check logs: `docker logs chroma-db`
- Verify the base URL in `application.properties` matches your Chroma instance

## Future Enhancements

- [x] Vector embeddings for semantic search (using Chroma)
- [ ] Better question parsing and validation
- [ ] Support for images in documents
- [ ] Quiz analytics and performance tracking
- [ ] Export quizzes to PDF
- [ ] Multiple document support for quiz generation
- [ ] Advanced RAG with query-based chunk selection
- [ ] Hybrid search (semantic + keyword)
- [ ] Embedding cache for faster processing

## License

This project is for educational purposes.
