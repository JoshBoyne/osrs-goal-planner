import { useState } from 'react';

const KEY = 'osrsTheme';

function readStoredTheme() {
    try {
        return localStorage.getItem(KEY);
    } catch {
        return null;
    }
}

export function getInitialTheme() {
    const stored = readStoredTheme();
    if (stored === 'light' || stored === 'dark') {
        return stored;
    }
    return window.matchMedia?.('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
}

export function applyTheme(theme) {
    document.documentElement.setAttribute('data-bs-theme', theme);
}

export function saveTheme(theme) {
    try {
        localStorage.setItem(KEY, theme);
    } catch {
        return false;
    }
    return true;
}

export function useTheme() {
    const [theme, setTheme] = useState(
        () => document.documentElement.getAttribute('data-bs-theme') ?? getInitialTheme(),
    );

    function toggleTheme() {
        const next = theme === 'dark' ? 'light' : 'dark';
        applyTheme(next);
        saveTheme(next);
        setTheme(next);
    }

    return { theme, toggleTheme };
}