package backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser
class GoalFilterTest {

    @Autowired
    private MockMvc mockMvc;

    private void createGoal(String json) throws Exception {
        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }

    @BeforeEach
    void createSampleGoals() throws Exception {
        createGoal("{\"type\":\"SKILL\",\"target\":\"Attack\",\"targetValue\":70}");
        createGoal("{\"type\":\"SKILL\",\"target\":\"Magic\",\"targetValue\":50,\"completed\":true}");
        createGoal("{\"type\":\"ITEM\",\"target\":\"Abyssal whip\",\"targetValue\":1}");
    }

    @Test
    void noFilters_returnsAllGoals() throws Exception {
        mockMvc.perform(get("/api/goals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void filterByType_skill_returnsOnlySkillGoals() throws Exception {
        mockMvc.perform(get("/api/goals").param("type", "SKILL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void filterByType_item_returnsOnlyItemGoals() throws Exception {
        mockMvc.perform(get("/api/goals").param("type", "ITEM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].target").value("Abyssal whip"));
    }

    @Test
    void filterByCompleted_true_returnsOnlyCompletedGoals() throws Exception {
        mockMvc.perform(get("/api/goals").param("completed", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].target").value("Magic"));
    }

    @Test
    void filterByCompleted_false_returnsOnlyUnfinishedGoals() throws Exception {
        mockMvc.perform(get("/api/goals").param("completed", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void filterByTypeAndCompleted_combinesBothFilters() throws Exception {
        mockMvc.perform(get("/api/goals")
                        .param("type", "SKILL")
                        .param("completed", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].target").value("Attack"));
    }

    @Test
    void filterByUnknownType_returns400() throws Exception {
        mockMvc.perform(get("/api/goals").param("type", "NOT_A_TYPE"))
                .andExpect(status().isBadRequest());
    }
}