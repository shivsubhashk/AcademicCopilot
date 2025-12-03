import React, { useState, useEffect } from 'react';
import {
  Paper,
  Typography,
  Button,
  Box,
  Alert,
  CircularProgress,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  TextField,
  Card,
  CardContent,
  Grid,
} from '@mui/material';
import { Quiz as QuizIcon } from '@mui/icons-material';
import axios from 'axios';
import { API_BASE_URL } from '../App';

function QuizGenerator() {
  const [documents, setDocuments] = useState([]);
  const [selectedDocumentId, setSelectedDocumentId] = useState('');
  const [numQuestions, setNumQuestions] = useState(5);
  const [difficulty, setDifficulty] = useState('medium');
  const [quizType, setQuizType] = useState('multiple-choice');
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState({ type: '', text: '' });
  const [generatedQuiz, setGeneratedQuiz] = useState(null);

  useEffect(() => {
    const loadData = async () => {
      await loadDocuments();
      const urlParams = new URLSearchParams(window.location.search);
      const docId = urlParams.get('documentId');
      if (docId) {
        setSelectedDocumentId(docId);
      }
    };
    loadData();
  }, []);

  const loadDocuments = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/documents`);
      setDocuments(response.data);
    } catch (error) {
      setMessage({ type: 'error', text: 'Failed to load documents' });
    }
  };

  const handleGenerate = async () => {
    if (!selectedDocumentId) {
      setMessage({ type: 'error', text: 'Please select a document' });
      return;
    }

    setLoading(true);
    setMessage({ type: '', text: '' });
    setGeneratedQuiz(null);

    try {
      const response = await axios.post(`${API_BASE_URL}/quizzes/generate`, {
        documentId: selectedDocumentId,
        numQuestions: numQuestions,
        difficulty: difficulty,
        quizType: quizType,
      });

      setGeneratedQuiz(response.data);
      setMessage({ type: 'success', text: 'Quiz generated successfully!' });
    } catch (error) {
      setMessage({
        type: 'error',
        text: error.response?.data?.message || 'Failed to generate quiz',
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <Paper elevation={3} sx={{ p: 4 }}>
      <Typography variant="h4" gutterBottom>
        Generate Quiz
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
        Generate a quiz from your uploaded documents using RAG
      </Typography>

      {message.text && (
        <Alert severity={message.type} sx={{ mb: 2 }} onClose={() => setMessage({ type: '', text: '' })}>
          {message.text}
        </Alert>
      )}

      <Grid container spacing={3}>
        <Grid item xs={12} md={6}>
          <FormControl fullWidth>
            <InputLabel>Select Document</InputLabel>
            <Select
              value={selectedDocumentId || ''}
              onChange={(e) => setSelectedDocumentId(e.target.value)}
              label="Select Document"
            >
              {documents.length === 0 ? (
                <MenuItem value="" disabled>No documents available</MenuItem>
              ) : (
                documents.map((doc) => (
                  <MenuItem key={doc.id} value={doc.id}>
                    {doc.name}
                  </MenuItem>
                ))
              )}
            </Select>
          </FormControl>
        </Grid>
        <Grid item xs={12} md={6}>
          <TextField
            fullWidth
            label="Number of Questions"
            type="number"
            value={numQuestions}
            onChange={(e) => setNumQuestions(parseInt(e.target.value) || 5)}
            inputProps={{ min: 1, max: 20 }}
          />
        </Grid>
        <Grid item xs={12} md={6}>
          <FormControl fullWidth>
            <InputLabel>Difficulty</InputLabel>
            <Select
              value={difficulty}
              onChange={(e) => setDifficulty(e.target.value)}
              label="Difficulty"
            >
              <MenuItem value="easy">Easy</MenuItem>
              <MenuItem value="medium">Medium</MenuItem>
              <MenuItem value="hard">Hard</MenuItem>
            </Select>
          </FormControl>
        </Grid>
        <Grid item xs={12} md={6}>
          <FormControl fullWidth>
            <InputLabel>Quiz Type</InputLabel>
            <Select
              value={quizType}
              onChange={(e) => setQuizType(e.target.value)}
              label="Quiz Type"
            >
              <MenuItem value="multiple-choice">Multiple Choice</MenuItem>
              <MenuItem value="true-false">True/False</MenuItem>
              <MenuItem value="short-answer">Short Answer</MenuItem>
            </Select>
          </FormControl>
        </Grid>
        <Grid item xs={12}>
          <Button
            variant="contained"
            color="primary"
            onClick={handleGenerate}
            disabled={loading || !selectedDocumentId}
            startIcon={loading ? <CircularProgress size={20} /> : <QuizIcon />}
            fullWidth
            size="large"
          >
            {loading ? 'Generating Quiz...' : 'Generate Quiz'}
          </Button>
        </Grid>

        {generatedQuiz && (
          <Grid item xs={12}>
            <Card>
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  Generated Quiz: {generatedQuiz.title}
                </Typography>
                <Typography variant="body2" color="text.secondary" gutterBottom>
                  {generatedQuiz.questions?.length || 0} questions
                </Typography>
                <Box sx={{ mt: 2 }}>
                  <Button
                    variant="outlined"
                    onClick={() => window.location.href = `/take-quiz?quizId=${generatedQuiz.id}`}
                  >
                    Take This Quiz
                  </Button>
                </Box>
              </CardContent>
            </Card>
          </Grid>
        )}
      </Grid>
    </Paper>
  );
}

export default QuizGenerator;

