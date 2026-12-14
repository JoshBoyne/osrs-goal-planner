package com.osrsplanner.tools;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PriceParserTest {

    private static final String MAPPING = """
            [
              {"examine":"A weapon from the abyss.","id":4151,"members":true,"lowalch":72000,"limit":70,"value":120001,"highalch":108000,"icon":"Abyssal whip.png","name":"Abyssal whip"},
              {"examine":"Some fish.","id":379,"members":false,"lowalch":6,"limit":10000,"value":12,"highalch":9,"icon":"Lobster.png","name":"Lobster"},
              {"id":99999}
            ]
            """;

    private static final String LATEST = """
            {"data":{
              "4151":{"high":1500000,"highTime":1760000000,"low":1480000,"lowTime":1760000010},
              "379":{"high":null,"highTime":null,"low":150,"lowTime":1760000020},
              "555":{"high":null,"highTime":null,"low":null,"lowTime":null},
              "abc":{"high":5,"low":4}
            }}
            """;

    @Test
    void parseMapping_keysItemsByLowerCaseName() {
        Map<String, ItemInfo> items = PriceParser.parseMapping(MAPPING);

        assertThat(items.get("abyssal whip")).isEqualTo(new ItemInfo(4151, "Abyssal whip"));
        assertThat(items.get("lobster")).isEqualTo(new ItemInfo(379, "Lobster"));
    }

    @Test
    void parseMapping_skipsEntriesWithoutAName() {
        assertThat(PriceParser.parseMapping(MAPPING)).hasSize(2);
    }

    @Test
    void parseMapping_rejectsAnObjectInsteadOfAList() {
        assertThatThrownBy(() -> PriceParser.parseMapping("{\"data\":{}}"))
                .isInstanceOf(PriceException.class);
    }

    @Test
    void parseMapping_rejectsInvalidJson() {
        assertThatThrownBy(() -> PriceParser.parseMapping("not json"))
                .isInstanceOf(PriceException.class);
    }

    @Test
    void parsePrices_usesTheHighPrice() {
        assertThat(PriceParser.parsePrices(LATEST).get(4151)).isEqualTo(1_500_000L);
    }

    @Test
    void parsePrices_fallsBackToTheLowPriceWhenThereIsNoHighPrice() {
        assertThat(PriceParser.parsePrices(LATEST).get(379)).isEqualTo(150L);
    }

    @Test
    void parsePrices_skipsItemsWithNoPriceAndNonNumericIds() {
        Map<Integer, Long> prices = PriceParser.parsePrices(LATEST);

        assertThat(prices).containsOnlyKeys(4151, 379);
    }

    @Test
    void parsePrices_rejectsDataWithoutADataField() {
        assertThatThrownBy(() -> PriceParser.parsePrices("[]"))
                .isInstanceOf(PriceException.class);
    }

    @Test
    void parsePrices_rejectsInvalidJson() {
        assertThatThrownBy(() -> PriceParser.parsePrices("<html>"))
                .isInstanceOf(PriceException.class);
    }
}