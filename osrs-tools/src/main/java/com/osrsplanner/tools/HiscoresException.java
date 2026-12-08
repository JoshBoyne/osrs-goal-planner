package com.osrsplanner.tools;

//the hiscores could not be reached or returned something unexpected
public class HiscoresException extends RuntimeException {

    public HiscoresException(String message) {
        super(message);
    }

    public HiscoresException(String message, Throwable cause) {
        super(message, cause);
    }
}