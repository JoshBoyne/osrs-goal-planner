package com.osrsplanner.tools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.Map;
import org.junit.jupiter.api.Test;

class GoalProgressCalculatorTest {

    @Test
    void partWayThroughASkill_reportsRemainingPercentAndHours() {
        //83 XP is exactly level 2; level 20 needs 4470 XP
        PlayerStats stats = new PlayerStats(Map.of("Attack", 83L));

        SkillProgress result = GoalProgressCalculator.skillProgress(stats, "Attack", 20, 1000);

        assertThat(result.currentLevel()).isEqualTo(2);
        assertThat(result.xpRemaining()).isEqualTo(4387);
        assertThat(result.percentComplete()).isCloseTo(1.857, within(0.001));
        assertThat(result.hoursRemaining()).isEqualTo(4.4);
        assertThat(result.achieved()).isFalse();
    }

    @Test
    void goalAlreadyReached_isAchievedWithZeroHours() {
        PlayerStats stats = new PlayerStats(Map.of("Slayer", 13_034_431L));

        SkillProgress result = GoalProgressCalculator.skillProgress(stats, "Slayer", 99, 40_000);

        assertThat(result.achieved()).isTrue();
        assertThat(result.xpRemaining()).isZero();
        assertThat(result.percentComplete()).isEqualTo(100.0);
        assertThat(result.hoursRemaining()).isEqualTo(0.0);
    }

    @Test
    void noTrainingRate_leavesHoursEmpty() {
        PlayerStats stats = new PlayerStats(Map.of("Attack", 83L));

        SkillProgress result = GoalProgressCalculator.skillProgress(stats, "Attack", 20, null);

        assertThat(result.hoursRemaining()).isNull();
        assertThat(result.xpRemaining()).isEqualTo(4387);
    }

    @Test
    void nonPositiveTrainingRate_leavesHoursEmpty() {
        PlayerStats stats = new PlayerStats(Map.of("Attack", 83L));

        SkillProgress result = GoalProgressCalculator.skillProgress(stats, "Attack", 20, 0);

        assertThat(result.hoursRemaining()).isNull();
    }

    @Test
    void unknownSkill_isRejected() {
        PlayerStats stats = new PlayerStats(Map.of("Attack", 83L));

        assertThatThrownBy(() -> GoalProgressCalculator.skillProgress(stats, "Basketweaving", 20, 1000))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void invalidTargetLevel_isRejected() {
        PlayerStats stats = new PlayerStats(Map.of("Attack", 83L));

        assertThatThrownBy(() -> GoalProgressCalculator.skillProgress(stats, "Attack", 100, 1000))
                .isInstanceOf(IllegalArgumentException.class);
    }
}