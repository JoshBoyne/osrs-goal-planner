package backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser
@TestPropertySource(properties = "app.goals.max=2")
class GoalLimitTest {

    private static final String VALID_GOAL =
            "{\"type\":\"SKILL\",\"target\":\"Attack\",\"targetValue\":50}";

    @Autowired
    private MockMvc mockMvc;

    private ResultActions createGoal() throws Exception {
        return mockMvc.perform(post("/api/goals")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_GOAL));
    }

    @Test
    void creatingGoals_upToTheLimit_succeeds() throws Exception {
        createGoal().andExpect(status().isCreated());
        createGoal().andExpect(status().isCreated());
    }

    @Test
    void creatingGoal_overTheLimit_returnsConflict() throws Exception {
        createGoal().andExpect(status().isCreated());
        createGoal().andExpect(status().isCreated());
        createGoal().andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
    }
}