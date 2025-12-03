import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, useNavigate, useLocation } from 'react-router-dom';
import {
  Container,
  AppBar,
  Toolbar,
  Typography,
  Box,
  Tabs,
  Tab,
} from '@mui/material';
import {
  Upload as UploadIcon,
  Quiz as QuizIcon,
  LibraryBooks as LibraryBooksIcon,
  Summarize as SummarizeIcon,
} from '@mui/icons-material';
import DocumentUpload from './components/DocumentUpload';
import QuizGenerator from './components/QuizGenerator';
import QuizTaker from './components/QuizTaker';
import DocumentList from './components/DocumentList';
import DocumentSummary from './components/DocumentSummary';
import './App.css';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';

function Navigation({ currentTab, setCurrentTab }) {
  const navigate = useNavigate();

  const handleTabChange = (event, newValue) => {
    setCurrentTab(newValue);
    if (newValue === 0) navigate('/');
    else if (newValue === 1) navigate('/documents');
    else if (newValue === 2) navigate('/generate-quiz');
    else if (newValue === 3) navigate('/take-quiz');
    else if (newValue === 4) navigate('/summary');
  };

  return (
    <AppBar position="static">
      <Toolbar>
        <LibraryBooksIcon sx={{ mr: 2 }} />
        <Typography variant="h6" component="div" sx={{ flexGrow: 1 }}>
          Academic Copilot
        </Typography>
        <Tabs value={currentTab} onChange={handleTabChange} textColor="inherit">
          <Tab label="Upload" icon={<UploadIcon />} iconPosition="start" />
          <Tab label="Documents" icon={<LibraryBooksIcon />} iconPosition="start" />
          <Tab label="Generate Quiz" icon={<QuizIcon />} iconPosition="start" />
          <Tab label="Take Quiz" icon={<QuizIcon />} iconPosition="start" />
          <Tab label="Summary" icon={<SummarizeIcon />} iconPosition="start" />
        </Tabs>
      </Toolbar>
    </AppBar>
  );
}

function AppContent() {
  const [currentTab, setCurrentTab] = useState(0);
  const location = useLocation();

  // Update tab based on current route
  useEffect(() => {
    const path = location.pathname;
    if (path === '/') setCurrentTab(0);
    else if (path === '/documents') setCurrentTab(1);
    else if (path === '/generate-quiz') setCurrentTab(2);
    else if (path === '/take-quiz') setCurrentTab(3);
    else if (path === '/summary') setCurrentTab(4);
  }, [location]);

  return (
    <Box sx={{ flexGrow: 1 }}>
      <Navigation currentTab={currentTab} setCurrentTab={setCurrentTab} />
      <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
        <Routes>
          <Route path="/" element={<DocumentUpload />} />
          <Route path="/documents" element={<DocumentList />} />
          <Route path="/generate-quiz" element={<QuizGenerator />} />
          <Route path="/take-quiz" element={<QuizTaker />} />
          <Route path="/summary" element={<DocumentSummary />} />
        </Routes>
      </Container>
    </Box>
  );
}

function App() {
  return (
    <Router>
      <AppContent />
    </Router>
  );
}

export default App;
export { API_BASE_URL };
