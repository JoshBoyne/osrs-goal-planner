import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { getAuthHeader, isLoggedIn, login, logout } from './auth.js';

beforeEach(() => {
    sessionStorage.clear();
});

afterEach(() => {
    vi.unstubAllGlobals();
});

describe('login', () => {
    it('stores a Basic header when the server accepts the credentials', async () => {
        vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: true, status: 204 }));

        await login('admin', 'secret');

        expect(getAuthHeader()).toBe('Basic ' + btoa('admin:secret'));
        expect(isLoggedIn()).toBe(true);
    });

    it('sends the credentials to the login check endpoint', async () => {
        const fetchMock = vi.fn().mockResolvedValue({ ok: true, status: 204 });
        vi.stubGlobal('fetch', fetchMock);

        await login('admin', 'secret');

        expect(fetchMock).toHaveBeenCalledWith(
            expect.stringContaining('/api/auth/check'),
            expect.objectContaining({
                headers: { Authorization: 'Basic ' + btoa('admin:secret') },
            }),
        );
    });

    it('rejects wrong credentials and stays logged out', async () => {
        vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false, status: 401 }));

        await expect(login('admin', 'nope')).rejects.toThrow('Wrong username or password');
        expect(isLoggedIn()).toBe(false);
    });

    it('reports a rate limit clearly', async () => {
        vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false, status: 429 }));

        await expect(login('admin', 'secret')).rejects.toThrow(/Too many attempts/);
    });

    it('reports when the server cannot be reached', async () => {
        vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('network down')));

        await expect(login('admin', 'secret')).rejects.toThrow('Could not reach the server');
    });
});

describe('logout', () => {
    it('removes the stored credentials', async () => {
        vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: true, status: 204 }));
        await login('admin', 'secret');

        logout();

        expect(isLoggedIn()).toBe(false);
        expect(getAuthHeader()).toBeNull();
    });
});