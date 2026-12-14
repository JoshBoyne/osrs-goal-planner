import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import { applyTheme, getInitialTheme } from './utils/theme.js';
import 'bootstrap/dist/css/bootstrap.min.css';
import App from './App.jsx';
import './styles/app.css';

applyTheme(getInitialTheme());
createRoot(document.getElementById('root')).render(
    <StrictMode>
        <BrowserRouter>
            <App />
        </BrowserRouter>
    </StrictMode>
);