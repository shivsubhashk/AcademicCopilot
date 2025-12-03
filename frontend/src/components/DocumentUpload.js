import React, { useState } from 'react';
import {
  Paper,
  Typography,
  Button,
  Box,
  Alert,
  CircularProgress,
  Card,
  CardContent,
  Grid,
  TextField,
} from '@mui/material';
import { CloudUpload as CloudUploadIcon } from '@mui/icons-material';
import axios from 'axios';
import { API_BASE_URL } from '../App';

function DocumentUpload() {
  const [file, setFile] = useState(null);
  const [documentName, setDocumentName] = useState('');
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState({ type: '', text: '' });

  const handleFileChange = (event) => {
    const selectedFile = event.target.files[0];
    if (selectedFile) {
      setFile(selectedFile);
      if (!documentName) {
        setDocumentName(selectedFile.name.replace(/\.[^/.]+$/, ''));
      }
    }
  };

  const handleUpload = async () => {
    if (!file) {
      setMessage({ type: 'error', text: 'Please select a file to upload' });
      return;
    }

    if (!documentName.trim()) {
      setMessage({ type: 'error', text: 'Please enter a document name' });
      return;
    }

    setLoading(true);
    setMessage({ type: '', text: '' });

    try {
      const formData = new FormData();
      formData.append('file', file);
      formData.append('name', documentName);

      const response = await axios.post(`${API_BASE_URL}/documents/upload`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });

      setMessage({ type: 'success', text: `Document "${response.data.name}" uploaded and processed successfully!` });
      setFile(null);
      setDocumentName('');
      document.getElementById('file-input').value = '';
    } catch (error) {
      setMessage({
        type: 'error',
        text: error.response?.data?.message || 'Failed to upload document',
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <Paper elevation={3} sx={{ p: 4 }}>
      <Typography variant="h4" gutterBottom>
        Upload Document
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
        Upload your class notes or documents to generate quizzes from them
      </Typography>

      {message.text && (
        <Alert severity={message.type} sx={{ mb: 2 }} onClose={() => setMessage({ type: '', text: '' })}>
          {message.text}
        </Alert>
      )}

      <Grid container spacing={3}>
        <Grid item xs={12}>
          <TextField
            fullWidth
            label="Document Name"
            value={documentName}
            onChange={(e) => setDocumentName(e.target.value)}
            placeholder="Enter a name for this document"
          />
        </Grid>
        <Grid item xs={12}>
          <Card>
            <CardContent>
              <Box sx={{ textAlign: 'center', py: 2 }}>
                <input
                  accept=".pdf,.txt,.doc,.docx,.md"
                  style={{ display: 'none' }}
                  id="file-input"
                  type="file"
                  onChange={handleFileChange}
                />
                <label htmlFor="file-input">
                  <Button
                    variant="outlined"
                    component="span"
                    startIcon={<CloudUploadIcon />}
                    size="large"
                  >
                    Select File
                  </Button>
                </label>
                {file && (
                  <Typography variant="body2" sx={{ mt: 2 }}>
                    Selected: {file.name} ({(file.size / 1024).toFixed(2)} KB)
                  </Typography>
                )}
              </Box>
            </CardContent>
          </Card>
        </Grid>
        <Grid item xs={12}>
          <Button
            variant="contained"
            color="primary"
            onClick={handleUpload}
            disabled={loading || !file}
            startIcon={loading ? <CircularProgress size={20} /> : <CloudUploadIcon />}
            fullWidth
            size="large"
          >
            {loading ? 'Uploading and Processing...' : 'Upload Document'}
          </Button>
        </Grid>
        <Grid item xs={12}>
          <Typography variant="caption" color="text.secondary">
            Supported formats: PDF, TXT, DOC, DOCX, MD
          </Typography>
        </Grid>
      </Grid>
    </Paper>
  );
}

export default DocumentUpload;

