package com.osrsplanner.tools;

//if price service couldnt be reached or returned something unexpected
public class PriceException extends RuntimeException{
    public PriceException(String message){
        super(message);
    }

    public PriceException(String message, Throwable cause){
        super(message,cause);
    }
}
