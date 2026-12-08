package com.osrsplanner.tools;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CachingHiscoresSource implements HiscoresSource{
    private record Entry(PlayerStats stats, Instant fetchedAt){

    }
    private final HiscoresSource delegate;
    private final Duration ttl;
    private final Clock clock;
    private final Map<String, Entry> cache = new ConcurrentHashMap<>();

    public CachingHiscoresSource(HiscoresSource delegate, Duration ttl) {
        this(delegate, ttl, Clock.systemUTC());
    }

    public CachingHiscoresSource(HiscoresSource delegate, Duration ttl, Clock clock) {
        this.delegate = delegate;
        this.ttl = ttl;
        this.clock = clock;
    }

    @Override
    public PlayerStats fetch(String player) {
        if (player == null || player.isBlank()) {
            return delegate.fetch(player); //lets the delegate reject it
        }
        String key = player.trim().toLowerCase(Locale.ROOT);
        Instant now = clock.instant();

        Entry cached = cache.get(key);
        if (cached != null && Duration.between(cached.fetchedAt(), now).compareTo(ttl) < 0) {
            return cached.stats();
        }

        PlayerStats fresh = delegate.fetch(player); //failures arent cached
        cache.put(key, new Entry(fresh, now));
        return fresh;
    }
}