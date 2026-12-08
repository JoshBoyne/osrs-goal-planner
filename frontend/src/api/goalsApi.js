const BASE_URL = import.meta.env.VITE_API_URL;

async function request(path, options = {}) {
    const response = await fetch(`${BASE_URL}${path}`, {
        headers: { 'Content-Type': 'application/json' },
        ...options,
    });

    if (response.status === 204) {
        return null;
    }

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        const error = new Error(data?.error || data?.detail || `Request failed (${response.status})`);
        error.status = response.status;
        throw error;
    }
    return data;
}

export const listGoals = () => request('/api/goals');

export const getGoal = (id) => request(`/api/goals/${id}`);

export const createGoal = (goal) =>
    request('/api/goals', { method: 'POST', body: JSON.stringify(goal) });

export const updateGoal = (id, goal) =>
    request(`/api/goals/${id}`, { method: 'PUT', body: JSON.stringify(goal) });

export const deleteGoal = (id) => request(`/api/goals/${id}`, { method: 'DELETE' });

export const getProgress = (id, player) =>
    request(`/api/goals/${id}/progress?player=${encodeURIComponent(player)}`);