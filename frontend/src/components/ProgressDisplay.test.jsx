import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import ProgressDisplay from './ProgressDisplay.jsx';

const progress = {
    percentComplete: 42.456,
    achieved: false,
    currentLevel: 60,
    currentXp: 273742,
    targetLevel: 70,
    xpRemaining: 500000,
    hoursRemaining: 12.5,
};

describe('ProgressDisplay', () => {
    it('shows the percentage to one decimal place', () => {
        render(<ProgressDisplay progress={progress} />);

        expect(screen.getByText('42.5%')).toBeInTheDocument();
    });

    it('caps the percentage at 100', () => {
        render(<ProgressDisplay progress={{ ...progress, percentComplete: 120 }} />);

        expect(screen.getByText('100.0%')).toBeInTheDocument();
    });

    it('shows the estimated hours', () => {
        render(<ProgressDisplay progress={progress} />);

        expect(screen.getByText('12.5 hours')).toBeInTheDocument();
    });

    it('asks for an XP rate when there is no time estimate', () => {
        render(<ProgressDisplay progress={{ ...progress, hoursRemaining: null }} />);

        expect(screen.getByText(/Add an XP per hour rate/)).toBeInTheDocument();
    });

    it('celebrates a reached goal', () => {
        render(<ProgressDisplay progress={{ ...progress, achieved: true }} />);

        expect(screen.getByText(/Goal reached/)).toBeInTheDocument();
    });

    it('does not celebrate an unfinished goal', () => {
        render(<ProgressDisplay progress={progress} />);

        expect(screen.queryByText(/Goal reached/)).not.toBeInTheDocument();
    });
});