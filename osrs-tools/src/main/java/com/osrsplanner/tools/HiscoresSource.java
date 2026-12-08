package com.osrsplanner.tools;

public interface HiscoresSource {

    /** @throws PlayerNotFoundException if the player does not exist
     *  @throws HiscoresException if the hiscores are unavailable or unreadable */
    PlayerStats fetch(String player);
}