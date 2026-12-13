package backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.BeforeEach;
import backend.security.RateLimitFilter;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GoalSecurityTest {

    private static final String VALID_GOAL =
            "{\"type\":\"SKILL\",\"target\":\"Attack\",\"targetValue\":50}";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void readingGoals_isPublic() throws Exception {
        mockMvc.perform(get("/api/goals"))
                .andExpect(status().isOk());
    }

    @Test
    void creatingGoal_withoutLogin_isUnauthorized() throws Exception {
        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_GOAL))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deletingGoal_withoutLogin_isUnauthorized() throws Exception {
        mockMvc.perform(delete("/api/goals/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void creatingGoal_withWrongPassword_isUnauthorized() throws Exception {
        mockMvc.perform(post("/api/goals")
                        .with(httpBasic("admin", "wrong-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_GOAL))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void creatingGoal_withCorrectLogin_isCreated() throws Exception {
        mockMvc.perform(post("/api/goals")
                        .with(httpBasic("admin", "dev-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_GOAL))
                .andExpect(status().isCreated());
    }

    @Test
    void loginCheck_withoutLogin_isUnauthorized() throws Exception {
        mockMvc.perform(get("/api/auth/check"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginCheck_withCorrectLogin_isNoContent() throws Exception {
        mockMvc.perform(get("/api/auth/check")
                        .with(httpBasic("admin", "dev-password")))
                .andExpect(status().isNoContent());
    }

    @Autowired
    private RateLimitFilter rateLimitFilter;

    @BeforeEach
    void clearRateLimits() {
        rateLimitFilter.reset();
    }
}