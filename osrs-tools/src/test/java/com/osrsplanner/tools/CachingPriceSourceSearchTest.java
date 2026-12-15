package com.osrsplanner.tools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CachingPriceSourceSearchTest {

    private static class FakeData implements PriceDataSource {
        @Override
        public Map<String, ItemInfo> mapping() {
            return Map.of(
                    "dragon hunter crossbow", new ItemInfo(21012, "Dragon hunter crossbow"),
                    "dragon crossbow", new ItemInfo(21902, "Dragon crossbow"),
                    "abyssal whip", new ItemInfo(4151, "Abyssal whip"),
                    "abyssal tentacle", new ItemInfo(12006, "Abyssal tentacle"));
        }

        @Override
        public Map<Integer, Long> latestPrices() {
            return Map.of(
                    21012, 150_000_000L,
                    21902, 100_000L,
                    4151, 1_500_000L,
                    12006, 2_000_000L);
        }
    }

    private final PriceSource source = new CachingPriceSource(
            new FakeData(), Clock.systemUTC(), Duration.ofHours(1), Duration.ofHours(1));

    @Test
    void aPartialNameWithOneMatchIsUsed() {
        assertThat(source.priceOf("hunter crossbow").name()).isEqualTo("Dragon hunter crossbow");
    }

    @Test
    void aSingleWordWithOneMatchIsUsed() {
        assertThat(source.priceOf("whip").price()).isEqualTo(1_500_000L);
    }

    @Test
    void anAmbiguousNameSuggestsTheMatches() {
        assertThatThrownBy(() -> source.priceOf("abyssal"))
                .isInstanceOf(ItemNotFoundException.class)
                .hasMessageContaining("Did you mean")
                .hasMessageContaining("Abyssal whip")
                .hasMessageContaining("Abyssal tentacle");
    }

    @Test
    void whenNoItemHasEveryWordTheClosestItemsAreSuggested() {
        assertThatThrownBy(() -> source.priceOf("Sunlight hunter crossbow"))
                .isInstanceOf(ItemNotFoundException.class)
                .hasMessageContaining("Sunlight hunter crossbow")
                .hasMessageContaining("Did you mean: Dragon hunter crossbow?");
    }

    @Test
    void nonsenseGetsNoSuggestions() {
        assertThatThrownBy(() -> source.priceOf("zzzz qqqq"))
                .isInstanceOf(ItemNotFoundException.class)
                .hasMessage("Item not found: zzzz qqqq");
    }

    @Test
    void veryShortInputIsNotMatchedAgainstEverything() {
        assertThatThrownBy(() -> source.priceOf("a"))
                .isInstanceOf(ItemNotFoundException.class)
                .hasMessage("Item not found: a");
    }

    @Test
    void anExactNameStillWorks() {
        assertThat(source.priceOf("Dragon crossbow").price()).isEqualTo(100_000L);
    }
}