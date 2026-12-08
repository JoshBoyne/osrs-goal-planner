package com.osrsplanner.tools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CachingHiscoresSourceTest {

    private static class FakeSource implements HiscoresSource {
        int calls;
        boolean failing;

        @Override
        public PlayerStats fetch(String player) {
            calls++;
            if (failing) {
                throw new HiscoresException("hiscores down");
            }
            return new PlayerStats(Map.of("attack", 83L));
        }
    }

    private static class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-12-08T12:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }

        void advance(Duration amount) {
            now = now.plus(amount);
        }
    }

    private final FakeSource source = new FakeSource();
    private final MutableClock clock = new MutableClock();
    private final CachingHiscoresSource cache =
            new CachingHiscoresSource(source, Duration.ofMinutes(5), clock);

    @Test
    void secondCallWithinTtl_usesTheCache() {
        cache.fetch("Zezima");
        cache.fetch("Zezima");

        assertThat(source.calls).isEqualTo(1);
    }

    @Test
    void callAfterTtl_fetchesAgain() {
        cache.fetch("Zezima");
        clock.advance(Duration.ofMinutes(6));
        cache.fetch("Zezima");

        assertThat(source.calls).isEqualTo(2);
    }

    @Test
    void differentPlayers_areCachedSeparately() {
        cache.fetch("Zezima");
        cache.fetch("Woox");

        assertThat(source.calls).isEqualTo(2);
    }

    @Test
    void playerNamesAreCaseInsensitive() {
        cache.fetch("Zezima");
        cache.fetch("  ZEZIMA ");

        assertThat(source.calls).isEqualTo(1);
    }

    @Test
    void failures_areNotCached() {
        source.failing = true;
        assertThatThrownBy(() -> cache.fetch("Zezima")).isInstanceOf(HiscoresException.class);

        source.failing = false;
        cache.fetch("Zezima");

        assertThat(source.calls).isEqualTo(2);
    }
}