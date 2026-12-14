import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { afterEach, describe, expect, it, vi } from 'vitest';
import GoalCard from './GoalCard.jsx';

const skillGoal = {
    id: 1,
    type: 'SKILL',
    target: 'Attack',
    targetValue: 70,
    xpPerHour: 50000,
    notes: 'Train at the Nightmare Zone',
    completed: false,
};

const itemGoal = {
    id: 2,
    type: 'ITEM',
    target: 'Abyssal whip',
    targetValue: 1,
    xpPerHour: null,
    notes: null,
    completed: false,
};

function renderCard(goal, onDelete = vi.fn()) {
    render(
        <MemoryRouter>
            <GoalCard goal={goal} onDelete={onDelete} />
        </MemoryRouter>,
    );
    return onDelete;
}

function logIn() {
    sessionStorage.setItem('osrsAuth', 'Basic abc123');
}

afterEach(() => {
    sessionStorage.clear();
});

describe('GoalCard', () => {
    it('hides Edit and Delete when logged out', () => {
        renderCard(skillGoal);

        expect(screen.queryByText('Edit')).not.toBeInTheDocument();
        expect(screen.queryByText('Delete')).not.toBeInTheDocument();
    });

    it('shows Edit and Delete when logged in', () => {
        logIn();
        renderCard(skillGoal);

        expect(screen.getByRole('button', { name: 'Edit' })).toHaveAttribute('href', '/goals/1/edit');
        expect(screen.getByRole('button', { name: 'Delete' })).toBeInTheDocument();
    });

    it('passes the goal to onDelete when Delete is clicked', async () => {
        logIn();
        const user = userEvent.setup();
        const onDelete = renderCard(skillGoal);

        await user.click(screen.getByRole('button', { name: 'Delete' }));

        expect(onDelete).toHaveBeenCalledWith(skillGoal);
    });

    it('links skill goals to their progress page', () => {
        renderCard(skillGoal);

        expect(screen.getByRole('button', { name: 'Progress' })).toHaveAttribute('href', '/goals/1');
    });

    it('has no progress link for item goals', () => {
        renderCard(itemGoal);

        expect(screen.queryByText('Progress')).not.toBeInTheDocument();
    });

    it('shows the notes', () => {
        renderCard(skillGoal);

        expect(screen.getByText('Train at the Nightmare Zone')).toBeInTheDocument();
    });

    it('shows a Completed badge for finished goals', () => {
        renderCard({ ...skillGoal, completed: true });

        expect(screen.getByText('Completed')).toBeInTheDocument();
    });

    it('shows a mini progress summary when progress is provided', () => {
        const progress = {
            percentComplete: 50,
            achieved: false,
            currentLevel: 60,
            targetLevel: 70,
            hoursRemaining: 4,
        };
        render(
            <MemoryRouter>
                <GoalCard goal={skillGoal} onDelete={vi.fn()} progress={progress} />
            </MemoryRouter>,
        );

        expect(screen.getByText(/Level 60 of 70/)).toBeInTheDocument();
    });

    it('shows no progress summary when none is provided', () => {
        renderCard(skillGoal);

        expect(screen.queryByText(/Level \d+ of \d+/)).not.toBeInTheDocument();
    });
});