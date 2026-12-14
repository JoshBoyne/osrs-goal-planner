package com.osrsplanner.tools;

public record ItemCost(
        String item,
        int quantity,
        long unitPrice,
        long totalCost,
        long gpOwned,
        long gpRemaining,
        double percentComplete,
        Double hoursRemaining,
        boolean achieved
) {
}
