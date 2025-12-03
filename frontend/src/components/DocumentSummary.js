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
  Card,
  CardContent,
  TextField,
  Grid,
  Divider,
  Avatar,
  List,
  ListItem,
  ListItemAvatar,
  ListItemText,
} from '@mui/material';
import { Summarize as SummarizeIcon, Chat as ChatIcon, Send as SendIcon, Person as PersonIcon, SmartToy as BotIcon } from '@mui/icons-material';
import axios from 'axios';
import { API_BASE_URL } from '../App';

function DocumentSummary() {
  const [documents, setDocuments] = useState([]);
  const [selectedDocumentId, setSelectedDocumentId] = useState('');
  const [summaryType, setSummaryType] = useState('comprehensive');
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState({ type: '', text: '' });
  const [summary, setSummary] = useState(null);
  const [selectedDocument, setSelectedDocument] = useState(null);
  const [chatMessages, setChatMessages] = useState([]);
  const [chatInput, setChatInput] = useState('');
  const [chatLoading, setChatLoading] = useState(false);

  useEffect(() => {
    loadDocuments();
    const urlParams = new URLSearchParams(window.location.search);
    const docId = urlParams.get('documentId');
    if (docId) {
      setSelectedDocumentId(docId);
    }
  }, []);

  useEffect(() => {
    if (selectedDocumentId) {
      const doc = documents.find(d => d.id.toString() === selectedDocumentId.toString());
      setSelectedDocument(doc);
    }
  }, [selectedDocumentId, documents]);

  const loadDocuments = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/documents`);
      setDocuments(response.data);
    } catch (error) {
      setMessage({ type: 'error', text: 'Failed to load documents' });
    }
  };

  const handleGenerateSummary = async () => {
    if (!selectedDocumentId) {
      setMessage({ type: 'error', text: 'Please select a document' });
      return;
    }

    setLoading(true);
    setMessage({ type: '', text: '' });
    setSummary(null);

    try {
      const response = await axios.post(`${API_BASE_URL}/summaries/generate`, {
        documentId: selectedDocumentId,
        summaryType: summaryType,
      });

      setSummary(response.data.summary);
      setMessage({ type: 'success', text: 'Summary generated successfully!' });
    } catch (error) {
      setMessage({
        type: 'error',
        text: error.response?.data?.message || 'Failed to generate summary',
      });
    } finally {
      setLoading(false);
    }
  };

  const handleCopySummary = () => {
    if (summary) {
      navigator.clipboard.writeText(summary);
      setMessage({ type: 'success', text: 'Summary copied to clipboard!' });
      setTimeout(() => setMessage({ type: '', text: '' }), 2000);
    }
  };

  const handleSendChatMessage = async () => {
    if (!selectedDocumentId || !chatInput.trim()) {
      return;
    }

    const userMessage = chatInput.trim();
    setChatInput('');
    setChatLoading(true);

    // Add user message to chat
    const newUserMessage = {
      type: 'user',
      content: userMessage,
      timestamp: new Date(),
    };
    setChatMessages((prev) => [...prev, newUserMessage]);

    try {
      const response = await axios.post(`${API_BASE_URL}/summaries/chat`, {
        documentId: selectedDocumentId,
        question: userMessage,
      });

      // Add bot response to chat
      const botMessage = {
        type: 'bot',
        content: response.data.answer,
        timestamp: new Date(),
      };
      setChatMessages((prev) => [...prev, botMessage]);
    } catch (error) {
      const errorMessage = {
        type: 'bot',
        content: error.response?.data?.message || 'Failed to get answer. Please try again.',
        timestamp: new Date(),
        error: true,
      };
      setChatMessages((prev) => [...prev, errorMessage]);
    } finally {
      setChatLoading(false);
    }
  };

  const handleChatKeyPress = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSendChatMessage();
    }
  };

  return (
    <Paper elevation={3} sx={{ p: 4 }}>
      <Typography variant="h4" gutterBottom>
        Document Summary
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
        Generate AI-powered summaries of your uploaded documents
      </Typography>

      {message.text && (
        <Alert 
          severity={message.type} 
          sx={{ mb: 2 }} 
          onClose={() => setMessage({ type: '', text: '' })}
        >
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
          <FormControl fullWidth>
            <InputLabel>Summary Type</InputLabel>
            <Select
              value={summaryType}
              onChange={(e) => setSummaryType(e.target.value)}
              label="Summary Type"
            >
              <MenuItem value="brief">Brief (2-3 sentences)</MenuItem>
              <MenuItem value="comprehensive">Comprehensive</MenuItem>
              <MenuItem value="detailed">Detailed (5-7 paragraphs)</MenuItem>
              <MenuItem value="bullet">Bullet Points</MenuItem>
            </Select>
          </FormControl>
        </Grid>

        {selectedDocument && (
          <Grid item xs={12}>
            <Card variant="outlined">
              <CardContent>
                <Typography variant="subtitle2" color="text.secondary" gutterBottom>
                  Document Info
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  File: {selectedDocument.fileName} | 
                  Type: {selectedDocument.fileType} | 
                  Chunks: {selectedDocument.chunkCount || 0}
                </Typography>
              </CardContent>
            </Card>
          </Grid>
        )}

        <Grid item xs={12}>
          <Button
            variant="contained"
            color="primary"
            onClick={handleGenerateSummary}
            disabled={loading || !selectedDocumentId}
            startIcon={loading ? <CircularProgress size={20} /> : <SummarizeIcon />}
            fullWidth
            size="large"
          >
            {loading ? 'Generating Summary...' : 'Generate Summary'}
          </Button>
        </Grid>

        {summary && (
          <Grid item xs={12}>
            <Card>
              <CardContent>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
                  <Typography variant="h6" gutterBottom>
                    Generated Summary
                  </Typography>
                  <Button
                    variant="outlined"
                    size="small"
                    onClick={handleCopySummary}
                  >
                    Copy Summary
                  </Button>
                </Box>
                <Paper
                  variant="outlined"
                  sx={{
                    p: 2,
                    backgroundColor: 'grey.50',
                    maxHeight: '500px',
                    overflowY: 'auto',
                    whiteSpace: 'pre-wrap',
                  }}
                >
                  <Typography variant="body1" component="div">
                    {summary}
                  </Typography>
                </Paper>
              </CardContent>
            </Card>
          </Grid>
        )}

        <Grid item xs={12}>
          <Divider sx={{ my: 2 }} />
          <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
            <ChatIcon sx={{ mr: 1 }} />
            <Typography variant="h5" gutterBottom>
              Chat with Document
            </Typography>
          </Box>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            Ask questions about the selected document and get AI-powered answers based on its content
          </Typography>
        </Grid>

        {selectedDocumentId && (
          <>
            <Grid item xs={12}>
              <Card variant="outlined" sx={{ maxHeight: '400px', display: 'flex', flexDirection: 'column' }}>
                <CardContent sx={{ flexGrow: 1, overflow: 'auto', p: 2 }}>
                  {chatMessages.length === 0 ? (
                    <Box sx={{ textAlign: 'center', py: 4, color: 'text.secondary' }}>
                      <ChatIcon sx={{ fontSize: 48, mb: 1, opacity: 0.5 }} />
                      <Typography variant="body2">
                        Start a conversation by asking a question about the document
                      </Typography>
                    </Box>
                  ) : (
                    <List>
                      {chatMessages.map((msg, index) => (
                        <ListItem
                          key={index}
                          sx={{
                            flexDirection: msg.type === 'user' ? 'row-reverse' : 'row',
                            alignItems: 'flex-start',
                            mb: 1,
                          }}
                        >
                          <ListItemAvatar>
                            <Avatar
                              sx={{
                                bgcolor: msg.type === 'user' ? 'primary.main' : 'secondary.main',
                              }}
                            >
                              {msg.type === 'user' ? <PersonIcon /> : <BotIcon />}
                            </Avatar>
                          </ListItemAvatar>
                          <ListItemText
                            primary={
                              <Paper
                                variant="outlined"
                                sx={{
                                  p: 2,
                                  bgcolor: msg.type === 'user' ? 'primary.light' : 'grey.100',
                                  maxWidth: '70%',
                                  ml: msg.type === 'user' ? 0 : 1,
                                  mr: msg.type === 'user' ? 1 : 0,
                                }}
                              >
                                <Typography
                                  variant="body1"
                                  sx={{
                                    whiteSpace: 'pre-wrap',
                                    color: msg.error ? 'error.main' : 'text.primary',
                                  }}
                                >
                                  {msg.content}
                                </Typography>
                              </Paper>
                            }
                            secondary={
                              <Typography variant="caption" color="text.secondary" sx={{ mt: 0.5 }}>
                                {new Date(msg.timestamp).toLocaleTimeString()}
                              </Typography>
                            }
                          />
                        </ListItem>
                      ))}
                      {chatLoading && (
                        <ListItem>
                          <ListItemAvatar>
                            <Avatar sx={{ bgcolor: 'secondary.main' }}>
                              <BotIcon />
                            </Avatar>
                          </ListItemAvatar>
                          <ListItemText
                            primary={
                              <Box sx={{ display: 'flex', alignItems: 'center' }}>
                                <CircularProgress size={20} sx={{ mr: 1 }} />
                                <Typography variant="body2" color="text.secondary">
                                  Thinking...
                                </Typography>
                              </Box>
                            }
                          />
                        </ListItem>
                      )}
                    </List>
                  )}
                </CardContent>
                <Divider />
                <Box sx={{ p: 2 }}>
                  <Box sx={{ display: 'flex', gap: 1 }}>
                    <TextField
                      fullWidth
                      placeholder="Ask a question about the document..."
                      value={chatInput}
                      onChange={(e) => setChatInput(e.target.value)}
                      onKeyPress={handleChatKeyPress}
                      disabled={chatLoading || !selectedDocumentId}
                      multiline
                      maxRows={3}
                      size="small"
                    />
                    <Button
                      variant="contained"
                      color="primary"
                      onClick={handleSendChatMessage}
                      disabled={chatLoading || !selectedDocumentId || !chatInput.trim()}
                      startIcon={<SendIcon />}
                    >
                      Send
                    </Button>
                  </Box>
                </Box>
              </Card>
            </Grid>
          </>
        )}

        {!selectedDocumentId && (
          <Grid item xs={12}>
            <Alert severity="info">
              Please select a document to start chatting
            </Alert>
          </Grid>
        )}
      </Grid>
    </Paper>
  );
}

export default DocumentSummary;

