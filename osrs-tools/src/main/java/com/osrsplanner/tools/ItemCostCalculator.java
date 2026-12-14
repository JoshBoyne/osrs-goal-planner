package com.osrsplanner.tools;

public final class ItemCostCalculator {

    private ItemCostCalculator() {
    }

    /**
     * gpOwned - GP the player already has towards the goal
     * gpPerHour - how much GP the player earns per hour
     */
    public static ItemCost itemCost(ItemPrice price, int quantity, Long gpOwned, Integer gpPerHour) {
        long totalCost;
        try {
            totalCost = Math.multiplyExact(price.price(), (long) quantity);
        } catch (ArithmeticException e) {
            totalCost = Long.MAX_VALUE;
        }

        long owned = gpOwned == null ? 0 : Math.max(0, gpOwned);
        long remaining = Math.max(0, totalCost - owned);
        boolean achieved = remaining == 0;
        double percent = achieved ? 100.0 : owned * 100.0 / totalCost;

        Double hours;
        if (achieved) {
            hours = 0.0;
        } else if (gpPerHour == null || gpPerHour <= 0) {
            hours = null;
        } else {
            hours = Math.round(remaining / (double) gpPerHour * 10) / 10.0;
        }

        return new ItemCost(price.name(), quantity, price.price(), totalCost,
                owned, remaining, percent, hours, achieved);
    }
}