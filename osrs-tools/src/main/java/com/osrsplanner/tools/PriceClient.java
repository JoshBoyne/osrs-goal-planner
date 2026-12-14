package com.osrsplanner.tools;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

//fetches the item data and prices from the OSRS wiki real time prices API
public class PriceClient implements PriceDataSource {

    private static final String BASE_URL = "https://prices.runescape.wiki/api/v1/osrs";
    private static final String USER_AGENT =
            "osrs-goal-planner (https://github.com/JoshBoyne/osrs-goal-planner)";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Override
    public Map<String, ItemInfo> mapping() {
        return PriceParser.parseMapping(get("/mapping"));
    }

    @Override
    public Map<Integer, Long> latestPrices() {
        return PriceParser.parsePrices(get("/latest"));
    }

    private String get(String path) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(15))
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new PriceException("The price service returned status " + response.statusCode());
            }
            return response.body();
        } catch (IOException e) {
            throw new PriceException("Could not reach the price service", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PriceException("Interrupted while contacting the price service", e);
        }
    }
}