package com.osrsplanner.tools;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class PriceParser {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private PriceParser() {
    }

    public static Map<String, ItemInfo> parseMapping(String json) {
        JsonNode root = read(json);
        if (!root.isArray()) {
            throw new PriceException("Unexpected item list format");
        }

        Map<String, ItemInfo> items = new HashMap<>();
        for (JsonNode node : root) {
            JsonNode id = node.get("id");
            JsonNode name = node.get("name");
            if (id == null || !id.canConvertToInt() || name == null || !name.isTextual()) {
                continue;
            }
            items.putIfAbsent(
                    name.asText().toLowerCase(Locale.ROOT),
                    new ItemInfo(id.asInt(), name.asText()));
        }
        return items;
    }

    public static Map<Integer, Long> parsePrices(String json) {
        JsonNode data = read(json).get("data");
        if (data == null || !data.isObject()) {
            throw new PriceException("Unexpected price format");
        }

        Map<Integer, Long> prices = new HashMap<>();
        data.fields().forEachRemaining(entry -> {
            Integer id = parseId(entry.getKey());
            Long price = pickPrice(entry.getValue());
            if (id != null && price != null) {
                prices.put(id, price);
            }
        });
        return prices;
    }

    private static Integer parseId(String text) {
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    //high price is what you would pay to buy right now
    private static Long pickPrice(JsonNode node) {
        for (String field : new String[] {"high", "low"}) {
            JsonNode value = node.get(field);
            if (value != null && value.canConvertToLong() && value.asLong() > 0) {
                return value.asLong();
            }
        }
        return null;
    }

    private static JsonNode read(String json) {
        if (json == null) {
            throw new PriceException("No price data received");
        }
        try {
            return MAPPER.readTree(json);
        } catch (JsonProcessingException e) {
            throw new PriceException("Could not read the price data", e);
        }
    }
}