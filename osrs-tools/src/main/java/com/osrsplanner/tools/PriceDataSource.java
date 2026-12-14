package com.osrsplanner.tools;
import java.util.Map;

//data behind the prices: the item list and latest price of every item
public interface PriceDataSource {
    //item names mapped to their id and actual name
    Map<String, ItemInfo> mapping();

    //latest price in GP for each item id htat has one
    Map<Integer, Long> latestPrices();
}
