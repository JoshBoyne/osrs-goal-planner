package com.osrsplanner.tools;

//the hiscores have no player with this name
public class PlayerNotFoundException extends RuntimeException {

    public PlayerNotFoundException(String player) {
        super("Player '" + player + "' was not found on the hiscores");
    }
}