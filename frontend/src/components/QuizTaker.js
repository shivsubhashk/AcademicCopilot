import React, { useState, useEffect } from 'react';
import {
  Paper,
  Typography,
  Button,
  Box,
  Alert,
  CircularProgress,
  Radio,
  RadioGroup,
  FormControlLabel,
  FormControl,
  Card,
  CardContent,
  TextField,
} from '@mui/material';
import { CheckCircle, Cancel } from '@mui/icons-material';
import axios from 'axios';
import { API_BASE_URL } from '../App';

function QuizTaker() {
  const [quizzes, setQuizzes] = useState([]);
  const [selectedQuizId, setSelectedQuizId] = useState('');
  const [quiz, setQuiz] = useState(null);
  const [answers, setAnswers] = useState({});
  const [loading, setLoading] = useState(false);
  const [submitted, setSubmitted] = useState(false);
  const [score, setScore] = useState(null);
  const [message, setMessage] = useState({ type: '', text: '' });

  useEffect(() => {
    loadQuizzes();
    const urlParams = new URLSearchParams(window.location.search);
    const quizId = urlParams.get('quizId');
    if (quizId) {
      setSelectedQuizId(quizId);
      loadQuiz(quizId);
    }
  }, []);

  const loadQuizzes = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/quizzes`);
      setQuizzes(response.data);
    } catch (error) {
      console.error('Failed to load quizzes', error);
    }
  };

  const loadQuiz = async (quizId) => {
    setLoading(true);
    try {
      const response = await axios.get(`${API_BASE_URL}/quizzes/${quizId}`);
      setQuiz(response.data);
      const initialAnswers = {};
      response.data.questions?.forEach((q) => {
        initialAnswers[q.id] = '';
      });
      setAnswers(initialAnswers);
    } catch (error) {
      setMessage({ type: 'error', text: 'Failed to load quiz' });
    } finally {
      setLoading(false);
    }
  };

  const handleAnswerChange = (questionId, answer) => {
    setAnswers({ ...answers, [questionId]: answer });
  };

  const handleSubmit = async () => {
    if (!quiz) return;

    setLoading(true);
    try {
      const response = await axios.post(`${API_BASE_URL}/quizzes/${quiz.id}/submit`, {
        answers: answers,
      });

      setScore(response.data);
      setSubmitted(true);
      setMessage({ type: 'success', text: 'Quiz submitted successfully!' });
    } catch (error) {
      setMessage({ type: 'error', text: 'Failed to submit quiz' });
    } finally {
      setLoading(false);
    }
  };

  if (loading && !quiz) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="400px">
        <CircularProgress />
      </Box>
    );
  }

  return (
    <Paper elevation={3} sx={{ p: 4 }}>
      <Typography variant="h4" gutterBottom>
        Take Quiz
      </Typography>

      {message.text && (
        <Alert severity={message.type} sx={{ mb: 2 }} onClose={() => setMessage({ type: '', text: '' })}>
          {message.text}
        </Alert>
      )}

      {!quiz ? (
        <Box>
          <FormControl fullWidth sx={{ mb: 2 }}>
            <Typography variant="body1" gutterBottom>
              Select a quiz to take:
            </Typography>
            <select
              value={selectedQuizId}
              onChange={(e) => {
                setSelectedQuizId(e.target.value);
                if (e.target.value) loadQuiz(e.target.value);
              }}
              style={{ padding: '10px', fontSize: '16px' }}
            >
              <option value="">-- Select Quiz --</option>
              {quizzes.map((q) => (
                <option key={q.id} value={q.id}>
                  {q.title}
                </option>
              ))}
            </select>
          </FormControl>
        </Box>
      ) : (
        <Box>
          <Typography variant="h5" gutterBottom>
            {quiz.title}
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
            {quiz.questions?.length || 0} questions
          </Typography>

          {quiz.questions?.map((question, index) => (
            <Card key={question.id} sx={{ mb: 2 }}>
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  Question {index + 1}: {question.question}
                </Typography>

                {question.type === 'multiple-choice' && (
                  <FormControl component="fieldset" fullWidth>
                    <RadioGroup
                      value={answers[question.id] || ''}
                      onChange={(e) => handleAnswerChange(question.id, e.target.value)}
                    >
                      {question.options?.map((option, optIndex) => (
                        <FormControlLabel
                          key={optIndex}
                          value={option}
                          control={<Radio />}
                          label={option}
                          disabled={submitted}
                        />
                      ))}
                    </RadioGroup>
                  </FormControl>
                )}

                {question.type === 'true-false' && (
                  <FormControl component="fieldset" fullWidth>
                    <RadioGroup
                      value={answers[question.id] || ''}
                      onChange={(e) => handleAnswerChange(question.id, e.target.value)}
                    >
                      <FormControlLabel
                        value="true"
                        control={<Radio />}
                        label="True"
                        disabled={submitted}
                      />
                      <FormControlLabel
                        value="false"
                        control={<Radio />}
                        label="False"
                        disabled={submitted}
                      />
                    </RadioGroup>
                  </FormControl>
                )}

                {question.type === 'short-answer' && (
                  <TextField
                    fullWidth
                    multiline
                    rows={3}
                    value={answers[question.id] || ''}
                    onChange={(e) => handleAnswerChange(question.id, e.target.value)}
                    disabled={submitted}
                    placeholder="Enter your answer"
                  />
                )}

                {submitted && score && (
                  <Box sx={{ mt: 2 }}>
                    {score.correctAnswers[question.id] ? (
                      <Box display="flex" alignItems="center" color="success.main">
                        <CheckCircle sx={{ mr: 1 }} />
                        <Typography variant="body2">Correct!</Typography>
                      </Box>
                    ) : (
                      <Box display="flex" alignItems="center" color="error.main">
                        <Cancel sx={{ mr: 1 }} />
                        <Typography variant="body2">
                          Incorrect. Correct answer: {question.correctAnswer}
                        </Typography>
                      </Box>
                    )}
                  </Box>
                )}
              </CardContent>
            </Card>
          ))}

          {score && (
            <Card sx={{ mt: 3, bgcolor: 'primary.light', color: 'primary.contrastText' }}>
              <CardContent>
                <Typography variant="h5" align="center">
                  Score: {score.totalCorrect} / {score.totalQuestions} ({score.percentage}%)
                </Typography>
              </CardContent>
            </Card>
          )}

          {!submitted && (
            <Box sx={{ mt: 3, textAlign: 'center' }}>
              <Button
                variant="contained"
                color="primary"
                onClick={handleSubmit}
                disabled={loading}
                size="large"
              >
                Submit Quiz
              </Button>
            </Box>
          )}
        </Box>
      )}
    </Paper>
  );
}

export default QuizTaker;

