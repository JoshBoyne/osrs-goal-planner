package com.osrsplanner.tools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class XpProgressTest {

    @Test
    void xpRemaining_fromZeroIsTheFullAmount() {
        assertThat(XpCalculator.xpRemaining(0, 2)).isEqualTo(83);
        assertThat(XpCalculator.xpRemaining(0, 99)).isEqualTo(13_034_431);
    }

    @Test
    void xpRemaining_isTheDifferenceToTheTarget() {
        assertThat(XpCalculator.xpRemaining(50, 2)).isEqualTo(33);
    }

    @Test
    void xpRemaining_isZeroWhenTargetReached() {
        assertThat(XpCalculator.xpRemaining(83, 2)).isZero();
    }

    @Test
    void xpRemaining_isZeroWhenPastTheTarget() {
        assertThat(XpCalculator.xpRemaining(100, 2)).isZero();
        assertThat(XpCalculator.xpRemaining(200_000_000, 99)).isZero();
    }

    @Test
    void xpRemaining_rejectsInvalidInput() {
        assertThatThrownBy(() -> XpCalculator.xpRemaining(-1, 50))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> XpCalculator.xpRemaining(0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> XpCalculator.xpRemaining(0, 100))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ----- percentComplete -----

    @Test
    void percentComplete_isZeroAtZeroXp() {
        assertThat(XpCalculator.percentComplete(0, 20)).isEqualTo(0.0);
    }

    @Test
    void percentComplete_isHalfwayAtHalfTheXp() {
        // level 20 needs 4470 XP, so 2235 is exactly half
        assertThat(XpCalculator.percentComplete(2235, 20)).isCloseTo(50.0, within(0.001));
    }

    @Test
    void percentComplete_is100WhenTargetReached() {
        assertThat(XpCalculator.percentComplete(83, 2)).isEqualTo(100.0);
    }

    @Test
    void percentComplete_isCappedAt100WhenPastTheTarget() {
        assertThat(XpCalculator.percentComplete(20_000_000, 99)).isEqualTo(100.0);
    }

    @Test
    void percentComplete_isAlways100ForLevelOne() {
        // level 1 needs 0 XP, so there is nothing left to do
        assertThat(XpCalculator.percentComplete(0, 1)).isEqualTo(100.0);
    }

    @Test
    void percentComplete_rejectsInvalidInput() {
        assertThatThrownBy(() -> XpCalculator.percentComplete(-1, 50))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> XpCalculator.percentComplete(0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> XpCalculator.percentComplete(0, 100))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void percentComplete_keepsDecimalPlaces() {
        // 83 / 4470 = 1.857%, which integer division would round down to 1
        assertThat(XpCalculator.percentComplete(83, 20)).isCloseTo(1.857, within(0.001));
    }
}