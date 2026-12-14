package com.osrsplanner.tools;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;

/**
 * Looks up the item prices , keeps the item list and price list in memory for a while
 * so the price service isnt called on every request
 * Any failures arent cached
 */
public class CachingPriceSource implements PriceSource {

    private final PriceDataSource data;
    private final Clock clock;
    private final Duration mappingTtl;
    private final Duration priceTtl;

    private Map<String, ItemInfo> mapping;
    private Instant mappingLoadedAt;
    private Map<Integer, Long> prices;
    private Instant pricesLoadedAt;

    public CachingPriceSource(PriceDataSource data, Clock clock, Duration mappingTtl, Duration priceTtl) {
        this.data = data;
        this.clock = clock;
        this.mappingTtl = mappingTtl;
        this.priceTtl = priceTtl;
    }

    @Override
    public synchronized ItemPrice priceOf(String itemName) {
        String wanted = itemName == null ? "" : itemName.trim();
        Instant now = clock.instant();

        if (mapping == null || !now.isBefore(mappingLoadedAt.plus(mappingTtl))) {
            mapping = data.mapping();
            mappingLoadedAt = now;
        }

        ItemInfo info = mapping.get(wanted.toLowerCase(Locale.ROOT));
        if (info == null) {
            throw new ItemNotFoundException("Item not found: " + wanted);
        }

        if (prices == null || !now.isBefore(pricesLoadedAt.plus(priceTtl))) {
            prices = data.latestPrices();
            pricesLoadedAt = now;
        }

        Long price = prices.get(info.id());
        if (price == null) {
            throw new ItemNotFoundException("No recent Grand Exchange price for " + info.name());
        }
        return new ItemPrice(info.id(), info.name(), price);
    }
}