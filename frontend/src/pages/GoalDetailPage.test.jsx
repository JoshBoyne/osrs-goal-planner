import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import GoalDetailPage from './GoalDetailPage.jsx';
import { getCost, getGoal } from '../api/goalsApi.js';

vi.mock('../api/goalsApi.js', () => ({
    getGoal: vi.fn(),
    getProgress: vi.fn(),
    getCost: vi.fn(),
}));

const itemGoal = {
    id: 1,
    type: 'ITEM',
    target: 'Abyssal whip',
    targetValue: 3,
    xpPerHour: 500000,
    notes: null,
    completed: false,
};

const cost = {
    item: 'Abyssal whip',
    quantity: 3,
    unitPrice: 1_200_000,
    totalCost: 3_600_000,
    gpOwned: 1_000_000,
    gpRemaining: 2_600_000,
    percentComplete: 27.8,
    hoursRemaining: 5.2,
    achieved: false,
};

function renderPage() {
    return render(
        <MemoryRouter initialEntries={['/goals/1']}>
            <Routes>
                <Route path="goals/:id" element={<GoalDetailPage />} />
            </Routes>
        </MemoryRouter>,
    );
}

describe('GoalDetailPage for an item goal', () => {
    beforeEach(() => {
        vi.clearAllMocks();
        getGoal.mockResolvedValue(itemGoal);
        getCost.mockResolvedValue(cost);
    });

    it('shows the cost as soon as the page loads', async () => {
        renderPage();

        expect(await screen.findByText('3,600,000 gp', { selector: 'dd' })).toBeInTheDocument();
        expect(getCost).toHaveBeenCalledWith('1');
    });

    it('recalculates using the GP the user has', async () => {
        const user = userEvent.setup();
        renderPage();
        await screen.findByLabelText('GP I have now');

        await user.type(screen.getByLabelText('GP I have now'), '1500000');
        await user.click(screen.getByRole('button', { name: 'Calculate' }));

        await waitFor(() => expect(getCost).toHaveBeenLastCalledWith('1', 1500000));
    });

    it('rejects a negative amount without calling the server again', async () => {
        const user = userEvent.setup();
        renderPage();
        await screen.findByLabelText('GP I have now');
        getCost.mockClear();

        await user.type(screen.getByLabelText('GP I have now'), '-5');
        await user.click(screen.getByRole('button', { name: 'Calculate' }));

        expect(await screen.findByText('GP must be a number that is 0 or more')).toBeInTheDocument();
        expect(getCost).not.toHaveBeenCalled();
    });

    it('shows the server message when the item has no price', async () => {
        getCost.mockReset();
        getCost.mockRejectedValue(new Error('Item not found: Abyssal whip'));
        renderPage();

        const alert = await screen.findByRole('alert');

        expect(alert).toHaveTextContent('Item not found: Abyssal whip');
    });
});