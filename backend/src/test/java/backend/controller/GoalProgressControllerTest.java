package backend.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.jayway.jsonpath.JsonPath;
import com.osrsplanner.tools.HiscoresException;
import com.osrsplanner.tools.HiscoresSource;
import com.osrsplanner.tools.PlayerNotFoundException;
import com.osrsplanner.tools.PlayerStats;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser
class GoalProgressControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HiscoresSource hiscores;

    private long createGoal(String json) throws Exception {
        String body = mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createSlayerGoal() throws Exception {
        return createGoal("""
                {"type":"SKILL","target":"Slayer","targetValue":90,"xpPerHour":40000}
                """);
    }

    @Test
    void progress_forSkillGoal_returnsCalculatedProgress() throws Exception {
        long id = createSlayerGoal();
        when(hiscores.fetch("Zezima")).thenReturn(new PlayerStats(Map.of("slayer", 83L)));

        mockMvc.perform(get("/api/goals/" + id + "/progress").param("player", "Zezima"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentXp").value(83))
                .andExpect(jsonPath("$.currentLevel").value(2))
                .andExpect(jsonPath("$.targetLevel").value(90))
                .andExpect(jsonPath("$.xpRemaining").value(5346249))
                .andExpect(jsonPath("$.hoursRemaining").value(133.7))
                .andExpect(jsonPath("$.achieved").value(false));
    }

    @Test
    void progress_whenGoalAlreadyReached_isAchieved() throws Exception {
        long id = createSlayerGoal();
        when(hiscores.fetch("Zezima")).thenReturn(new PlayerStats(Map.of("slayer", 13_034_431L)));

        mockMvc.perform(get("/api/goals/" + id + "/progress").param("player", "Zezima"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.achieved").value(true))
                .andExpect(jsonPath("$.xpRemaining").value(0))
                .andExpect(jsonPath("$.percentComplete").value(100.0));
    }

    @Test
    void progress_forItemGoal_returns400() throws Exception {
        long id = createGoal("""
                {"type":"ITEM","target":"Abyssal whip","targetValue":1}
                """);

        mockMvc.perform(get("/api/goals/" + id + "/progress").param("player", "Zezima"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void progress_withoutPlayerParameter_returns400() throws Exception {
        long id = createSlayerGoal();

        mockMvc.perform(get("/api/goals/" + id + "/progress"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void progress_forMissingGoal_returns404() throws Exception {
        mockMvc.perform(get("/api/goals/999999/progress").param("player", "Zezima"))
                .andExpect(status().isNotFound());
    }

    @Test
    void progress_forUnknownPlayer_returns404() throws Exception {
        long id = createSlayerGoal();
        when(hiscores.fetch("Nobody")).thenThrow(new PlayerNotFoundException("Nobody"));

        mockMvc.perform(get("/api/goals/" + id + "/progress").param("player", "Nobody"))
                .andExpect(status().isNotFound());
    }

    @Test
    void progress_whenHiscoresAreDown_returns502() throws Exception {
        long id = createSlayerGoal();
        when(hiscores.fetch("Zezima")).thenThrow(new HiscoresException("down"));

        mockMvc.perform(get("/api/goals/" + id + "/progress").param("player", "Zezima"))
                .andExpect(status().isBadGateway());
    }
}