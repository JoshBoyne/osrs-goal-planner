import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { createGoal, listGoals } from './goalsApi.js';

function respondWith(status, body) {
    const fetchMock = vi.fn().mockResolvedValue({
        ok: status >= 200 && status < 300,
        status,
        json: () => Promise.resolve(body),
    });
    vi.stubGlobal('fetch', fetchMock);
    return fetchMock;
}

beforeEach(() => {
    sessionStorage.clear();
});

afterEach(() => {
    vi.unstubAllGlobals();
});

describe('listGoals', () => {
    it('requests the plain list when there are no filters', async () => {
        const fetchMock = respondWith(200, []);

        await listGoals();

        expect(fetchMock.mock.calls[0][0].endsWith('/api/goals')).toBe(true);
    });

    it('adds type and completed filters to the query string', async () => {
        const fetchMock = respondWith(200, []);

        await listGoals({ type: 'SKILL', completed: 'false' });

        expect(fetchMock.mock.calls[0][0].endsWith('/api/goals?type=SKILL&completed=false')).toBe(true);
    });

    it('ignores empty filters', async () => {
        const fetchMock = respondWith(200, []);

        await listGoals({ type: '', completed: '' });

        expect(fetchMock.mock.calls[0][0].endsWith('/api/goals')).toBe(true);
    });
});

describe('createGoal', () => {
    const goal = { type: 'SKILL', target: 'Attack', targetValue: 70 };

    it('posts the goal as JSON', async () => {
        const fetchMock = respondWith(201, { id: 1, ...goal });

        await createGoal(goal);

        const options = fetchMock.mock.calls[0][1];
        expect(options.method).toBe('POST');
        expect(options.body).toBe(JSON.stringify(goal));
        expect(options.headers['Content-Type']).toBe('application/json');
    });

    it('sends the login header when logged in', async () => {
        sessionStorage.setItem('osrsAuth', 'Basic abc123');
        const fetchMock = respondWith(201, { id: 1, ...goal });

        await createGoal(goal);

        expect(fetchMock.mock.calls[0][1].headers.Authorization).toBe('Basic abc123');
    });

    it('tells the user to log in when the server answers 401', async () => {
        respondWith(401, {});

        await expect(createGoal(goal)).rejects.toThrow('You must be logged in to do that');
    });

    it('shows the error message sent by the server', async () => {
        respondWith(409, { error: 'Goal limit reached (200).' });

        await expect(createGoal(goal)).rejects.toThrow('Goal limit reached (200).');
    });
});