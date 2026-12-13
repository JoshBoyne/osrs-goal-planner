import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import GoalFilters from './GoalFilters.jsx';

const noFilters = { type: '', completed: '' };

describe('GoalFilters', () => {
    it('reports a change of goal type', async () => {
        const user = userEvent.setup();
        const onChange = vi.fn();
        render(<GoalFilters filters={noFilters} onChange={onChange} />);

        await user.selectOptions(screen.getByLabelText('Goal type'), 'SKILL');

        expect(onChange).toHaveBeenCalledWith({ type: 'SKILL', completed: '' });
    });

    it('reports a change of goal status', async () => {
        const user = userEvent.setup();
        const onChange = vi.fn();
        render(<GoalFilters filters={noFilters} onChange={onChange} />);

        await user.selectOptions(screen.getByLabelText('Goal status'), 'true');

        expect(onChange).toHaveBeenCalledWith({ type: '', completed: 'true' });
    });

    it('hides the clear button when no filter is active', () => {
        render(<GoalFilters filters={noFilters} onChange={vi.fn()} />);

        expect(screen.queryByRole('button', { name: 'Clear filters' })).not.toBeInTheDocument();
    });

    it('clears all filters from the clear button', async () => {
        const user = userEvent.setup();
        const onChange = vi.fn();
        render(<GoalFilters filters={{ type: 'ITEM', completed: 'true' }} onChange={onChange} />);

        await user.click(screen.getByRole('button', { name: 'Clear filters' }));

        expect(onChange).toHaveBeenCalledWith({ type: '', completed: '' });
    });
});