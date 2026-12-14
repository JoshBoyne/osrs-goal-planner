import { act, renderHook } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { applyTheme, getInitialTheme, saveTheme, useTheme } from './theme.js';

function mockSystemPrefersDark(matches) {
    window.matchMedia = vi.fn().mockReturnValue({ matches });
}

beforeEach(() => {
    localStorage.clear();
    document.documentElement.removeAttribute('data-bs-theme');
});

afterEach(() => {
    delete window.matchMedia;
});

describe('getInitialTheme', () => {
    it('uses the saved choice', () => {
        localStorage.setItem('osrsTheme', 'dark');

        expect(getInitialTheme()).toBe('dark');
    });

    it('ignores unknown saved values', () => {
        localStorage.setItem('osrsTheme', 'purple');

        expect(getInitialTheme()).toBe('light');
    });

    it('follows a dark system setting when nothing is saved', () => {
        mockSystemPrefersDark(true);

        expect(getInitialTheme()).toBe('dark');
    });

    it('follows a light system setting when nothing is saved', () => {
        mockSystemPrefersDark(false);

        expect(getInitialTheme()).toBe('light');
    });

    it('prefers the saved choice over the system setting', () => {
        mockSystemPrefersDark(true);
        localStorage.setItem('osrsTheme', 'light');

        expect(getInitialTheme()).toBe('light');
    });
});

describe('applyTheme and saveTheme', () => {
    it('sets the theme attribute on the page', () => {
        applyTheme('dark');

        expect(document.documentElement.getAttribute('data-bs-theme')).toBe('dark');
    });

    it('stores the choice', () => {
        saveTheme('dark');

        expect(localStorage.getItem('osrsTheme')).toBe('dark');
    });
});

describe('useTheme', () => {
    it('toggles between light and dark and remembers the choice', () => {
        applyTheme('light');
        const { result } = renderHook(() => useTheme());
        expect(result.current.theme).toBe('light');

        act(() => result.current.toggleTheme());

        expect(result.current.theme).toBe('dark');
        expect(document.documentElement.getAttribute('data-bs-theme')).toBe('dark');
        expect(localStorage.getItem('osrsTheme')).toBe('dark');

        act(() => result.current.toggleTheme());

        expect(result.current.theme).toBe('light');
    });
});