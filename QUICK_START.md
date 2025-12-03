# Quick Start Guide - Academic Copilot

## Prerequisites Check

1. **Java 17+**: `java -version`
2. **Maven**: `mvn -version`
3. **Node.js**: `node -version`
4. **Docker**: `docker --version` (for Chroma)
5. **Ollama**: `ollama --version`

## Step-by-Step Setup

### 1. Start Chroma Vector Database

```bash
cd backend
docker-compose up -d
```

Verify Chroma is running:
```bash
curl http://localhost:8000/api/v1/heartbeat
```

### 2. Start Ollama and Pull Models

```bash
# Start Ollama (if not running)
ollama serve

# In another terminal, pull required models
ollama pull llama2
ollama pull nomic-embed-text
```

### 3. Start Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend will start on `http://localhost:8080`

### 4. Start Frontend

```bash
cd frontend
npm install
npm start
```

Frontend will start on `http://localhost:3000`

## Verify Everything is Running

```bash
# Check Chroma
curl http://localhost:8000/api/v1/heartbeat

# Check Ollama
curl http://localhost:11434/api/tags

# Check Backend
curl http://localhost:8080/actuator/health

# Check Frontend (open in browser)
open http://localhost:3000
```

## First Use

1. **Upload a Document**:
   - Go to "Upload" tab
   - Enter document name
   - Select a PDF, TXT, DOC, DOCX, or MD file
   - Click "Upload Document"
   - Wait for processing (embeddings will be generated and stored in Chroma)

2. **Generate a Quiz**:
   - Go to "Generate Quiz" tab
   - Select your document
   - Choose number of questions, difficulty, and quiz type
   - Click "Generate Quiz"
   - The system uses semantic search via Chroma to find relevant chunks

3. **Take the Quiz**:
   - Go to "Take Quiz" tab
   - Select the generated quiz
   - Answer the questions
   - Submit and see your score

## Troubleshooting

### Chroma not starting
```bash
docker logs chroma-db
docker-compose restart
```

### Embeddings failing
- Check Ollama is running: `ollama list`
- Ensure `nomic-embed-text` model is pulled: `ollama pull nomic-embed-text`
- Check backend logs for embedding errors

### Slow quiz generation
- This is normal for first-time embedding generation
- Subsequent queries will be faster as Chroma caches results
- Consider using a faster embedding model if needed

## Performance Tips

1. **Use fast embedding models**: `nomic-embed-text` is optimized for speed
2. **Chroma is persistent**: Data persists in Docker volume, so restarts don't lose data
3. **Batch processing**: Multiple documents can be processed in parallel
4. **Caching**: Chroma caches frequently accessed embeddings

## Next Steps

- Upload multiple documents
- Experiment with different quiz types and difficulties
- Try generating quizzes from different document sections
- Check the backend logs to see semantic search in action

