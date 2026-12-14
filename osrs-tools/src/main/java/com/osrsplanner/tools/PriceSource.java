package com.osrsplanner.tools;


public interface PriceSource {
    //current GE price for an item (case insensitive)
    ItemPrice priceOf(String itemName);
}
