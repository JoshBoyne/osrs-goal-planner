import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import ItemCostDisplay from './ItemCostDisplay.jsx';

const cost = {
    item: 'Abyssal whip',
    quantity: 3,
    unitPrice: 1_200_000,
    totalCost: 3_600_000,
    gpOwned: 1_000_000,
    gpRemaining: 2_600_000,
    percentComplete: 27.777,
    hoursRemaining: 5.2,
    achieved: false,
};

describe('ItemCostDisplay', () => {
    it('shows the price, total and remaining GP', () => {
        render(<ItemCostDisplay cost={cost} />);

        expect(screen.getByText('1,200,000 gp')).toBeInTheDocument();
        expect(screen.getByText('3,600,000 gp')).toBeInTheDocument();
        expect(screen.getByText('2,600,000 gp')).toBeInTheDocument();
    });

    it('shows the percentage rounded to one decimal place', () => {
        render(<ItemCostDisplay cost={cost} />);

        expect(screen.getByText('27.8%')).toBeInTheDocument();
    });

    it('shows the estimated hours', () => {
        render(<ItemCostDisplay cost={cost} />);

        expect(screen.getByText('5.2 hours')).toBeInTheDocument();
    });

    it('asks for a GP per hour rate when there is no estimate', () => {
        render(<ItemCostDisplay cost={{ ...cost, hoursRemaining: null }} />);

        expect(screen.getByText(/Add a GP per hour rate/)).toBeInTheDocument();
    });

    it('says so when the goal is already affordable', () => {
        render(
            <ItemCostDisplay
                cost={{ ...cost, gpOwned: 4_000_000, gpRemaining: 0, percentComplete: 100, hoursRemaining: 0, achieved: true }}
            />,
        );

        expect(screen.getByText(/enough GP to buy this/)).toBeInTheDocument();
    });
});