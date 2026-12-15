package com.osrsplanner.tools;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Looks up the item prices from the data source, keeps the item list and the price list
 * in memory so the price servuce isnt called on every request - failsures arent cahced
 *
 * If the name isnt an exact match, a unique partial match is used otherwise the error
 * suggests the closest items
 */
public class CachingPriceSource implements PriceSource {

    private static final int MAX_SUGGESTIONS = 5;
    private static final int MIN_WORD_LENGTH = 3;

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
            info = closestMatch(wanted);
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

    //returns the one item that contains every word thats type or shows suggestions
    private ItemInfo closestMatch(String wanted) {
        List<String> words = Arrays.stream(wanted.toLowerCase(Locale.ROOT).split("\\s+"))
                .filter(word -> word.length() >= MIN_WORD_LENGTH)
                .toList();
        if (words.isEmpty()) {
            throw new ItemNotFoundException("Item not found: " + wanted);
        }

        List<ItemInfo> containingAll = mapping.values().stream()
                .filter(item -> wordsMatched(item, words) == words.size())
                .toList();
        if (containingAll.size() == 1) {
            return containingAll.get(0);
        }

        List<ItemInfo> candidates = containingAll;
        if (candidates.isEmpty()) {
            int best = mapping.values().stream()
                    .mapToInt(item -> wordsMatched(item, words))
                    .max()
                    .orElse(0);
            candidates = best == 0
                    ? List.of()
                    : mapping.values().stream()
                    .filter(item -> wordsMatched(item, words) == best)
                    .toList();
        }

        List<String> suggestions = candidates.stream()
                .sorted(Comparator.comparingInt((ItemInfo item) -> item.name().length())
                        .thenComparing(ItemInfo::name))
                .limit(MAX_SUGGESTIONS)
                .map(ItemInfo::name)
                .toList();

        String message = "Item not found: " + wanted;
        if (!suggestions.isEmpty()) {
            message += ". Did you mean: " + String.join(", ", suggestions) + "?";
        }
        throw new ItemNotFoundException(message);
    }

    private static int wordsMatched(ItemInfo item, List<String> words) {
        String name = item.name().toLowerCase(Locale.ROOT);
        return (int) words.stream().filter(name::contains).count();
    }
}