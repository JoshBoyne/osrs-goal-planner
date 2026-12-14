package com.osrsplanner.tools;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ItemCostCalculatorTest {

    private static final ItemPrice WHIP = new ItemPrice(4151, "Abyssal whip", 1_000_000L);

    @Test
    void totalCostIsPriceTimesQuantity() {
        ItemCost cost = ItemCostCalculator.itemCost(WHIP, 3, null, null);

        assertThat(cost.item()).isEqualTo("Abyssal whip");
        assertThat(cost.unitPrice()).isEqualTo(1_000_000L);
        assertThat(cost.totalCost()).isEqualTo(3_000_000L);
    }

    @Test
    void withNoGpOwnedEverythingRemains() {
        ItemCost cost = ItemCostCalculator.itemCost(WHIP, 3, null, null);

        assertThat(cost.gpOwned()).isZero();
        assertThat(cost.gpRemaining()).isEqualTo(3_000_000L);
        assertThat(cost.percentComplete()).isZero();
        assertThat(cost.achieved()).isFalse();
    }

    @Test
    void partialProgressIsCalculated() {
        ItemCost cost = ItemCostCalculator.itemCost(WHIP, 3, 1_500_000L, null);

        assertThat(cost.gpRemaining()).isEqualTo(1_500_000L);
        assertThat(cost.percentComplete()).isEqualTo(50.0);
    }

    @Test
    void negativeGpOwnedCountsAsZero() {
        ItemCost cost = ItemCostCalculator.itemCost(WHIP, 3, -100L, null);

        assertThat(cost.gpOwned()).isZero();
        assertThat(cost.gpRemaining()).isEqualTo(3_000_000L);
    }

    @Test
    void goalIsAchievedWhenGpOwnedCoversTheCost() {
        ItemCost cost = ItemCostCalculator.itemCost(WHIP, 3, 5_000_000L, 500_000);

        assertThat(cost.achieved()).isTrue();
        assertThat(cost.gpRemaining()).isZero();
        assertThat(cost.percentComplete()).isEqualTo(100.0);
        assertThat(cost.hoursRemaining()).isEqualTo(0.0);
    }

    @Test
    void hoursAreRemainingGpDividedByTheHourlyRate() {
        ItemCost cost = ItemCostCalculator.itemCost(WHIP, 3, 1_500_000L, 500_000);

        assertThat(cost.hoursRemaining()).isEqualTo(3.0);
    }

    @Test
    void hoursAreRoundedToOneDecimalPlace() {
        ItemCost cost = ItemCostCalculator.itemCost(WHIP, 1, null, 300_000);

        assertThat(cost.hoursRemaining()).isEqualTo(3.3);
    }

    @Test
    void noHourEstimateWithoutARate() {
        assertThat(ItemCostCalculator.itemCost(WHIP, 1, null, null).hoursRemaining()).isNull();
        assertThat(ItemCostCalculator.itemCost(WHIP, 1, null, 0).hoursRemaining()).isNull();
        assertThat(ItemCostCalculator.itemCost(WHIP, 1, null, -5).hoursRemaining()).isNull();
    }

    @Test
    void absurdlyLargeTotalsDoNotOverflow() {
        ItemPrice huge = new ItemPrice(1, "Huge", Long.MAX_VALUE);

        assertThat(ItemCostCalculator.itemCost(huge, 2, null, null).totalCost()).isEqualTo(Long.MAX_VALUE);
    }
}