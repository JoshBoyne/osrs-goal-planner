import { getAuthHeader } from './auth.js';

const BASE_URL = import.meta.env.VITE_API_URL;

async function request(path, options = {}) {
    const headers = { ...options.headers };
    if (options.body) {
        headers['Content-Type'] = 'application/json';
    }
    const auth = getAuthHeader();
    if (auth) {
        headers.Authorization = auth;
    }

    let response;
    try {
        response = await fetch(`${BASE_URL}${path}`, { ...options, headers });
    } catch {
        throw new Error('Could not reach the server');
    }

    if (response.status === 401) {
        throw new Error('You must be logged in to do that');
    }
    if (!response.ok) {
        let message = `Request failed (${response.status})`;
        try {
            const body = await response.json();
            if (body.error) {
                message = body.error;
            }
        } catch {
            // no JSON body, keep the default message
        }
        throw new Error(message);
    }

    return response.status === 204 ? null : response.json();
}

export const listGoals = ({ type, completed } = {}) => {
    const params = new URLSearchParams();
    if (type) params.set('type', type);
    if (completed !== undefined && completed !== '') params.set('completed', completed);
    const query = params.toString();
    return request(`/api/goals${query ? `?${query}` : ''}`);
};

export const getGoal = (id) => request(`/api/goals/${id}`);

export const createGoal = (goal) =>
    request('/api/goals', { method: 'POST', body: JSON.stringify(goal) });

export const updateGoal = (id, goal) =>
    request(`/api/goals/${id}`, { method: 'PUT', body: JSON.stringify(goal) });

export const deleteGoal = (id) => request(`/api/goals/${id}`, { method: 'DELETE' });

export const getProgress = (id, player) =>
    request(`/api/goals/${id}/progress?player=${encodeURIComponent(player)}`);

export const getCost = (id, gp) => {
    const params = new URLSearchParams();
    if (gp !== undefined && gp !== '' && gp !== null) params.set('gp', gp);
    const query = params.toString();
    return request(`/api/goals/${id}/cost${query ? `?${query}` : ''}`);
};