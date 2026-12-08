package com.osrsplanner.tools;

//how far a player is from a target level in one skill
public record SkillProgress(
        String skill,
        long currentXp,
        int currentLevel,
        int targetLevel,
        long xpRemaining,
        double percentComplete,
        Double hoursRemaining,
        boolean achieved) {
}