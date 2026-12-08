package com.osrsplanner.tools;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

// fetches a players stats from the official OSRS hiscores
public class HiscoresClient implements HiscoresSource {

    private static final String URL =
            "https://secure.runescape.com/m=hiscore_oldschool/index_lite.json?player=";
    private static final String USER_AGENT =
            "osrs-goal-planner - NCI student project (Cloud Application Development)";

    private final HttpClient http;

    public HiscoresClient() {
        this(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
    }

    public HiscoresClient(HttpClient http) {
        this.http = http;
    }

    @Override
    public PlayerStats fetch(String player) {
        if (player == null || player.isBlank()) {
            throw new IllegalArgumentException("Player name must not be blank");
        }
        HttpRequest request = HttpRequest.newBuilder(
                        URI.create(URL + URLEncoder.encode(player.trim(), StandardCharsets.UTF_8)))
                .timeout(Duration.ofSeconds(10))
                .header("User-Agent", USER_AGENT)
                .GET()
                .build();
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 404) {
                throw new PlayerNotFoundException(player);
            }
            if (response.statusCode() != 200) {
                throw new HiscoresException("Hiscores returned HTTP " + response.statusCode());
            }
            return HiscoresParser.parse(response.body());
        } catch (IOException e) {
            throw new HiscoresException("Could not reach the hiscores", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new HiscoresException("Request to the hiscores was interrupted", e);
        }
    }
}