package com.osrsplanner.tools;

//item is unknown or doesnt have any recent GE price
public class ItemNotFoundException extends PriceException{
    public ItemNotFoundException(String message){
        super(message);
    }
}
