package com.osrsplanner.tools;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// A player's XP per skill, looked up by skill name (case-insensitive)
public record PlayerStats(Map<String, Long> xpBySkill) {

    public PlayerStats {
        Map<String, Long> normalised = new HashMap<>();
        xpBySkill.forEach((skill, xp) -> normalised.put(skill.toLowerCase(Locale.ROOT), xp));
        xpBySkill = Map.copyOf(normalised);
    }

    public long xp(String skill) {
        Long xp = xpBySkill.get(skill.toLowerCase(Locale.ROOT));
        if (xp == null) {
            throw new IllegalArgumentException("Unknown skill: " + skill);
        }
        return xp;
    }
}