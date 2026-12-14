import { beforeEach, describe, expect, it, vi } from 'vitest';
import { getProgress } from '../api/goalsApi.js';
import { loadProgress } from './loadProgress.js';

vi.mock('../api/goalsApi.js', () => ({ getProgress: vi.fn() }));

const skillGoal = (id) => ({ id, type: 'SKILL', target: 'Attack', targetValue: 70 });
const itemGoal = (id) => ({ id, type: 'ITEM', target: 'Abyssal whip', targetValue: 1 });

beforeEach(() => {
    vi.resetAllMocks();
});

describe('loadProgress', () => {
    it('returns progress keyed by goal id', async () => {
        getProgress.mockImplementation((id) => Promise.resolve({ percentComplete: id * 10 }));

        const result = await loadProgress([skillGoal(1), skillGoal(2)], 'Zezima');

        expect(result.byId).toEqual({ 1: { percentComplete: 10 }, 2: { percentComplete: 20 } });
        expect(result.error).toBeNull();
    });

    it('passes the player name through', async () => {
        getProgress.mockResolvedValue({});

        await loadProgress([skillGoal(7)], 'Zezima');

        expect(getProgress).toHaveBeenCalledWith(7, 'Zezima');
    });

    it('only requests skill goals', async () => {
        getProgress.mockResolvedValue({});

        await loadProgress([skillGoal(1), itemGoal(2)], 'Zezima');

        expect(getProgress).toHaveBeenCalledTimes(1);
        expect(getProgress).toHaveBeenCalledWith(1, 'Zezima');
    });

    it('keeps the successes and reports the first error when some requests fail', async () => {
        getProgress.mockImplementation((id) =>
            id === 2 ? Promise.reject(new Error('boom')) : Promise.resolve({ percentComplete: 5 }),
        );

        const result = await loadProgress([skillGoal(1), skillGoal(2), skillGoal(3)], 'Zezima');

        expect(Object.keys(result.byId)).toEqual(['1', '3']);
        expect(result.error).toBe('boom');
    });

    it('stops after the first batch when every request fails', async () => {
        getProgress.mockRejectedValue(new Error('Player not found'));
        const goals = [1, 2, 3, 4, 5, 6, 7].map(skillGoal);

        const result = await loadProgress(goals, 'NoSuchPlayer');

        expect(getProgress).toHaveBeenCalledTimes(5);
        expect(result.byId).toEqual({});
        expect(result.error).toBe('Player not found');
    });

    it('handles an empty list', async () => {
        const result = await loadProgress([], 'Zezima');

        expect(getProgress).not.toHaveBeenCalled();
        expect(result).toEqual({ byId: {}, error: null });
    });
});