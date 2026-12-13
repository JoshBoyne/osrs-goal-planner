import { render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { afterEach, describe, expect, it } from 'vitest';
import RequireLogin from './RequireLogin.jsx';

function renderProtectedPage() {
    render(
        <MemoryRouter initialEntries={['/secret']}>
            <Routes>
                <Route path="/login" element={<p>Login page</p>} />
                <Route
                    path="/secret"
                    element={
                        <RequireLogin>
                            <p>Secret page</p>
                        </RequireLogin>
                    }
                />
            </Routes>
        </MemoryRouter>,
    );
}

afterEach(() => {
    sessionStorage.clear();
});

describe('RequireLogin', () => {
    it('sends logged-out visitors to the login page', () => {
        renderProtectedPage();

        expect(screen.getByText('Login page')).toBeInTheDocument();
        expect(screen.queryByText('Secret page')).not.toBeInTheDocument();
    });

    it('shows the page to logged-in users', () => {
        sessionStorage.setItem('osrsAuth', 'Basic abc123');
        renderProtectedPage();

        expect(screen.getByText('Secret page')).toBeInTheDocument();
    });
});