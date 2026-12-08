package com.osrsplanner.tools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class HiscoresParserTest {

    private static final String SAMPLE = """
            {"skills":[
              {"id":0,"name":"Overall","rank":1583674,"level":1466,"xp":27957906},
              {"id":1,"name":"Attack","rank":1567248,"level":76,"xp":1343681},
              {"id":4,"name":"Hitpoints","rank":null,"level":1,"xp":null},
              {"id":19,"name":"Slayer","rank":-1,"level":1,"xp":-1}
            ],"activities":[]}
            """;

    @Test
    void parse_readsXpBySkillName() {
        PlayerStats stats = HiscoresParser.parse(SAMPLE);

        assertThat(stats.xp("Attack")).isEqualTo(1_343_681);
        assertThat(stats.xp("Overall")).isEqualTo(27_957_906);
    }

    @Test
    void parse_treatsNullXpAsZero() {
        assertThat(HiscoresParser.parse(SAMPLE).xp("Hitpoints")).isZero();
    }

    @Test
    void parse_treatsNegativeXpAsZero() {
        assertThat(HiscoresParser.parse(SAMPLE).xp("Slayer")).isZero();
    }

    @Test
    void skillLookupIsCaseInsensitive() {
        PlayerStats stats = HiscoresParser.parse(SAMPLE);

        assertThat(stats.xp("ATTACK")).isEqualTo(1_343_681);
        assertThat(stats.xp("attack")).isEqualTo(1_343_681);
    }

    @Test
    void unknownSkill_isRejected() {
        PlayerStats stats = HiscoresParser.parse(SAMPLE);

        assertThatThrownBy(() -> stats.xp("Basketweaving"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void parse_malformedJson_throwsHiscoresException() {
        assertThatThrownBy(() -> HiscoresParser.parse("this is not json {"))
                .isInstanceOf(HiscoresException.class);
    }

    @Test
    void parse_missingSkillsList_throwsHiscoresException() {
        assertThatThrownBy(() -> HiscoresParser.parse("{\"activities\":[]}"))
                .isInstanceOf(HiscoresException.class);
    }
}