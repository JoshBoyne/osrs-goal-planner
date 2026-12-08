package com.osrsplanner.tools;

public final class XpCalculator {

    public static final int MAX_LEVEL = 99;
    private static final long[] XP_TABLE = buildTable();

    private XpCalculator(){

    }

    private static long[] buildTable(){
        long[] table = new long[MAX_LEVEL +1];
        long points = 0;
        for(int level = 1; level <= MAX_LEVEL; level++){
            table[level] = points /4;
            points += (long) Math.floor(level + 300 * Math.pow(2, level / 7.0));
        }
        return table;
    }

    // total xp needed to reach the given level (1-99)
    public static long xpForLevel(int level) {
        if (level < 1 || level > MAX_LEVEL) {
            throw new IllegalArgumentException(
                    "Level must be between 1 and " + MAX_LEVEL + " but was " + level);
        }
        return XP_TABLE[level];
    }

    // the level (1-99) a player with this much xp has reached
    public static int levelForXp(long xp){
        if(xp < 0){
            throw new IllegalArgumentException("XP cant be negative but was " +xp);
        }
        for(int level = MAX_LEVEL; level >= 1; level --){
            if(xp >= XP_TABLE[level]){
                return level;
            }
        }
        return 1;
    }

    //XP still needed to reach target level. Returns 0 if the player is already at or past it
    public static long xpRemaining(long currentXp, int targetLevel){
        requireNonNegative(currentXp);
        long needed = xpForLevel(targetLevel);
        return Math.max(0, needed - currentXp);
    }

    /**
     * progress towards the target level as a % from 0 - 100,
     * compared against the total xp needed for that level
     */
    public static double percentComplete(long currentXp, int targetLevel){
        requireNonNegative(currentXp);
        long needed = xpForLevel(targetLevel);
        if(needed == 0 || currentXp >= needed){
            return 100.0;
        }
        return currentXp * 100.0 / needed;
    }

    private static void requireNonNegative(long xp){
        if (xp < 0) {
            throw new IllegalArgumentException("XP cant be negative but was "+xp);
        }
    }

}
