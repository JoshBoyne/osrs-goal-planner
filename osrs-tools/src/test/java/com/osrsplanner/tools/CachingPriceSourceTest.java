package com.osrsplanner.tools;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CachingPriceSourceTest {

    private static final Duration MAPPING_TTL = Duration.ofHours(24);
    private static final Duration PRICE_TTL = Duration.ofMinutes(5);

    private static class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-12-14T12:00:00Z");

        void advance(Duration amount) {
            now = now.plus(amount);
        }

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
    }

    private static class FakeData implements PriceDataSource {
        int mappingCalls;
        int priceCalls;
        boolean failing;

        @Override
        public Map<String, ItemInfo> mapping() {
            mappingCalls++;
            if (failing) {
                throw new PriceException("down");
            }
            return Map.of(
                    "abyssal whip", new ItemInfo(4151, "Abyssal whip"),
                    "mystery item", new ItemInfo(1, "Mystery item"));
        }

        @Override
        public Map<Integer, Long> latestPrices() {
            priceCalls++;
            if (failing) {
                throw new PriceException("down");
            }
            return Map.of(4151, 1_500_000L);
        }
    }

    private MutableClock clock;
    private FakeData data;
    private CachingPriceSource source;

    @BeforeEach
    void setUp() {
        clock = new MutableClock();
        data = new FakeData();
        source = new CachingPriceSource(data, clock, MAPPING_TTL, PRICE_TTL);
    }

    @Test
    void returnsThePriceOfAKnownItem() {
        assertThat(source.priceOf("Abyssal whip"))
                .isEqualTo(new ItemPrice(4151, "Abyssal whip", 1_500_000L));
    }

    @Test
    void ignoresCaseAndSurroundingSpaces() {
        assertThat(source.priceOf("  ABYSSAL whip  ").name()).isEqualTo("Abyssal whip");
    }

    @Test
    void unknownItemIsReported() {
        assertThatThrownBy(() -> source.priceOf("Not a real item"))
                .isInstanceOf(ItemNotFoundException.class)
                .hasMessageContaining("Not a real item");
    }

    @Test
    void itemWithoutARecentPriceIsReported() {
        assertThatThrownBy(() -> source.priceOf("Mystery item"))
                .isInstanceOf(ItemNotFoundException.class)
                .hasMessageContaining("Mystery item");
    }

    @Test
    void repeatedLookupsUseTheCache() {
        source.priceOf("Abyssal whip");
        source.priceOf("Abyssal whip");

        assertThat(data.mappingCalls).isEqualTo(1);
        assertThat(data.priceCalls).isEqualTo(1);
    }

    @Test
    void pricesRefreshAfterTheirTimeToLive() {
        source.priceOf("Abyssal whip");
        clock.advance(PRICE_TTL.plusSeconds(1));
        source.priceOf("Abyssal whip");

        assertThat(data.priceCalls).isEqualTo(2);
        assertThat(data.mappingCalls).isEqualTo(1);
    }

    @Test
    void itemListRefreshesAfterItsTimeToLive() {
        source.priceOf("Abyssal whip");
        clock.advance(MAPPING_TTL.plusSeconds(1));
        source.priceOf("Abyssal whip");

        assertThat(data.mappingCalls).isEqualTo(2);
    }

    @Test
    void failuresAreNotCached() {
        data.failing = true;
        assertThatThrownBy(() -> source.priceOf("Abyssal whip"))
                .isInstanceOf(PriceException.class);

        data.failing = false;

        assertThat(source.priceOf("Abyssal whip").price()).isEqualTo(1_500_000L);
    }
}