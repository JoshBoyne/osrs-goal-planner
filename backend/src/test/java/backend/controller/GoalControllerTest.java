package backend.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.security.test.context.support.WithMockUser;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // each test rolls back, so tests don't affect each other
@WithMockUser
class GoalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String SLAYER_90 = """
            {"type":"SKILL","target":"Slayer","targetValue":90,"xpPerHour":40000,"notes":"Main goal"}
            """;

    private long createGoal(String json) throws Exception {
        String body = mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    // ----- create -----

    @Test
    void create_validSkillGoal_returns201WithBody() throws Exception {
        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SLAYER_90))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.type").value("SKILL"))
                .andExpect(jsonPath("$.target").value("Slayer"))
                .andExpect(jsonPath("$.targetValue").value(90))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void create_validItemGoal_returns201() throws Exception {
        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"ITEM","target":"Abyssal whip","targetValue":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("ITEM"));
    }

    @Test
    void create_levelAbove99_returns400() throws Exception {
        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"SKILL","target":"Slayer","targetValue":100}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_unknownSkill_returns400() throws Exception {
        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"SKILL","target":"Basketweaving","targetValue":50}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_blankTarget_returns400() throws Exception {
        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"SKILL","target":"","targetValue":50}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_missingType_returns400() throws Exception {
        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"target":"Slayer","targetValue":50}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_nonPositiveTargetValue_returns400() throws Exception {
        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"ITEM","target":"Abyssal whip","targetValue":0}
                                """))
                .andExpect(status().isBadRequest());
    }

    // ----- read -----

    @Test
    void getById_existingGoal_returns200() throws Exception {
        long id = createGoal(SLAYER_90);

        mockMvc.perform(get("/api/goals/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.target").value("Slayer"));
    }

    @Test
    void getById_missingGoal_returns404() throws Exception {
        mockMvc.perform(get("/api/goals/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void list_returnsAllGoals() throws Exception {
        createGoal(SLAYER_90);
        createGoal("""
                {"type":"ITEM","target":"Abyssal whip","targetValue":1}
                """);

        mockMvc.perform(get("/api/goals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // ----- update -----

    @Test
    void update_existingGoal_returns200WithNewValues() throws Exception {
        long id = createGoal(SLAYER_90);

        mockMvc.perform(put("/api/goals/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"SKILL","target":"Slayer","targetValue":99,"completed":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetValue").value(99))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void update_invalidData_returns400() throws Exception {
        long id = createGoal(SLAYER_90);

        mockMvc.perform(put("/api/goals/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"SKILL","target":"Slayer","targetValue":150}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_missingGoal_returns404() throws Exception {
        mockMvc.perform(put("/api/goals/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SLAYER_90))
                .andExpect(status().isNotFound());
    }

    // ----- delete -----

    @Test
    void delete_existingGoal_returns204AndGoalIsGone() throws Exception {
        long id = createGoal(SLAYER_90);

        mockMvc.perform(delete("/api/goals/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/goals/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_missingGoal_returns404() throws Exception {
        mockMvc.perform(delete("/api/goals/999999"))
                .andExpect(status().isNotFound());
    }
}