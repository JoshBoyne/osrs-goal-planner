package com.osrsplanner.tools;

//combines a players stats with a goal to produce one progress result.
public final class GoalProgressCalculator {

    private GoalProgressCalculator() {
    }

    public static SkillProgress skillProgress(
            PlayerStats stats, String skill, int targetLevel, Integer xpPerHour) {
        long currentXp = stats.xp(skill);
        long remaining = XpCalculator.xpRemaining(currentXp, targetLevel);
        double percent = XpCalculator.percentComplete(currentXp, targetLevel);
        boolean achieved = remaining == 0;

        Double hours;
        if (achieved) {
            hours = 0.0;
        } else if (xpPerHour != null && xpPerHour > 0) {
            hours = Math.round(remaining / (double) xpPerHour * 10) / 10.0;
        } else {
            hours = null;
        }

        return new SkillProgress(
                skill,
                currentXp,
                XpCalculator.levelForXp(currentXp),
                targetLevel,
                remaining,
                percent,
                hours,
                achieved);
    }
}