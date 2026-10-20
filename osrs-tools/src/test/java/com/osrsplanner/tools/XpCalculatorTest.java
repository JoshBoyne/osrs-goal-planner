package com.osrsplanner.tools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class XpCalculatorTest {

    @ParameterizedTest(name = "level {0} needs {1} XP")
    @CsvSource({
            "1, 0",
            "2, 83",
            "10, 1154",
            "20, 4470",
            "30, 13363",
            "40, 37224",
            "50, 101333",
            "60, 273742",
            "70, 737627",
            "80, 1986068",
            "90, 5346332",
            "92, 6517253",
            "99, 13034431"
    })
    void xpForLevel_returnsKnownValues(int level, long expectedXp) {
        assertThat(XpCalculator.xpForLevel(level)).isEqualTo(expectedXp);
    }

    @Test
    void xpForLevel_rejectsLevelsOutsideOneToNinetyNine() {
        assertThatThrownBy(() -> XpCalculator.xpForLevel(0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> XpCalculator.xpForLevel(100))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest(name = "{0} XP is level {1}")
    @CsvSource({
            "0, 1",
            "82, 1",
            "83, 2",
            "13034430, 98",
            "13034431, 99",
            "200000000, 99"
    })
    void levelForXp_returnsExpectedLevel(long xp, int expectedLevel) {
        assertThat(XpCalculator.levelForXp(xp)).isEqualTo(expectedLevel);
    }

    @Test
    void levelForXp_rejectsNegativeXp() {
        assertThatThrownBy(() -> XpCalculator.levelForXp(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void levelForXp_roundTripsWithXpForLevel() {
        for (int level = 1; level <= XpCalculator.MAX_LEVEL; level++) {
            long xp = XpCalculator.xpForLevel(level);
            assertThat(XpCalculator.levelForXp(xp)).isEqualTo(level);
            if (level > 1) {
                assertThat(XpCalculator.levelForXp(xp - 1)).isEqualTo(level - 1);
            }
        }
    }
}