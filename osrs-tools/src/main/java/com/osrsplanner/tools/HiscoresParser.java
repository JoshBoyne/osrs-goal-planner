package com.osrsplanner.tools;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;

//turns the hiscores JSON into PlayerStats, skills are read by name, never by position.
public final class HiscoresParser {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private HiscoresParser() {
    }

    public static PlayerStats parse(String json) {
        try {
            JsonNode root = MAPPER.readTree(json);
            JsonNode skills = root == null ? null : root.get("skills");
            if (skills == null || !skills.isArray()) {
                throw new HiscoresException("Unexpected hiscores response: no skills list");
            }
            Map<String, Long> xp = new HashMap<>();
            for (JsonNode skill : skills) {
                JsonNode name = skill.get("name");
                if (name == null || !name.isTextual()) {
                    continue;
                }
                JsonNode value = skill.get("xp");
                //unranked skills come back as null or -1, so they are treated as 0 XP
                long amount = (value == null || !value.isNumber()) ? 0 : Math.max(0, value.asLong());
                xp.put(name.asText(), amount);
            }
            return new PlayerStats(xp);
        } catch (JsonProcessingException e) {
            throw new HiscoresException("Could not read the hiscores response", e);
        }
    }
}