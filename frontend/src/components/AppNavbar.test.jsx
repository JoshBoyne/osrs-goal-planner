import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import AppNavbar from './AppNavbar.jsx';

function renderNavbar() {
    render(
        <MemoryRouter>
            <AppNavbar />
        </MemoryRouter>,
    );
}

beforeEach(() => {
    document.documentElement.removeAttribute('data-bs-theme');
});

afterEach(() => {
    sessionStorage.clear();
    localStorage.clear();
});

describe('AppNavbar', () => {
    it('offers the admin login when logged out', () => {
        renderNavbar();

        expect(screen.getByText('Admin login')).toBeInTheDocument();
        expect(screen.queryByText('Log out')).not.toBeInTheDocument();
        expect(screen.queryByText('New goal')).not.toBeInTheDocument();
    });

    it('shows New goal and Log out when logged in', () => {
        sessionStorage.setItem('osrsAuth', 'Basic abc123');
        renderNavbar();

        expect(screen.getByText('New goal')).toBeInTheDocument();
        expect(screen.getByText('Log out')).toBeInTheDocument();
        expect(screen.queryByText('Admin login')).not.toBeInTheDocument();
    });

    it('switches between light and dark mode', async () => {
        const user = userEvent.setup();
        renderNavbar();

        await user.click(screen.getByRole('button', { name: 'Switch to dark mode' }));

        expect(document.documentElement.getAttribute('data-bs-theme')).toBe('dark');
        expect(screen.getByRole('button', { name: 'Switch to light mode' })).toBeInTheDocument();
    });
});