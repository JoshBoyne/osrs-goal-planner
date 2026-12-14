import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import GoalProgressMini from './GoalProgressMini.jsx';

const progress = {
    percentComplete: 42.456,
    achieved: false,
    currentLevel: 60,
    targetLevel: 70,
    hoursRemaining: 12.5,
};

describe('GoalProgressMini', () => {
    it('shows the percentage and the levels', () => {
        render(<GoalProgressMini progress={progress} />);

        expect(screen.getByText(/42\.5%/)).toBeInTheDocument();
        expect(screen.getByText(/Level 60 of 70/)).toBeInTheDocument();
    });

    it('shows the hours left', () => {
        render(<GoalProgressMini progress={progress} />);

        expect(screen.getByText(/12\.5 h left/)).toBeInTheDocument();
    });

    it('leaves out the hours when there is no estimate', () => {
        render(<GoalProgressMini progress={{ ...progress, hoursRemaining: null }} />);

        expect(screen.queryByText(/h left/)).not.toBeInTheDocument();
    });

    it('says the goal is reached when achieved', () => {
        render(<GoalProgressMini progress={{ ...progress, achieved: true }} />);

        expect(screen.getByText('Goal reached')).toBeInTheDocument();
        expect(screen.queryByText(/h left/)).not.toBeInTheDocument();
    });
});