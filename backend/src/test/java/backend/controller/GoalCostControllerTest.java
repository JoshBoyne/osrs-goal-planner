package backend.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.entity.Goal;
import backend.entity.GoalType;
import backend.repository.GoalRepository;
import com.osrsplanner.tools.ItemNotFoundException;
import com.osrsplanner.tools.ItemPrice;
import com.osrsplanner.tools.PriceException;
import com.osrsplanner.tools.PriceSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GoalCostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GoalRepository repository;

    @MockitoBean
    private PriceSource priceSource;

    private Long saveGoal(GoalType type, String target, int targetValue, Integer perHour) {
        Goal goal = new Goal();
        goal.setType(type);
        goal.setTarget(target);
        goal.setTargetValue(targetValue);
        goal.setXpPerHour(perHour);
        return repository.save(goal).getId();
    }

    @Test
    void cost_forItemGoal_returnsTheBreakdown() throws Exception {
        when(priceSource.priceOf("Abyssal whip"))
                .thenReturn(new ItemPrice(4151, "Abyssal whip", 1_000_000L));
        Long id = saveGoal(GoalType.ITEM, "Abyssal whip", 3, 500_000);

        mockMvc.perform(get("/api/goals/" + id + "/cost").param("gp", "1500000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.item").value("Abyssal whip"))
                .andExpect(jsonPath("$.unitPrice").value(1_000_000))
                .andExpect(jsonPath("$.totalCost").value(3_000_000))
                .andExpect(jsonPath("$.gpRemaining").value(1_500_000))
                .andExpect(jsonPath("$.percentComplete").value(50.0))
                .andExpect(jsonPath("$.hoursRemaining").value(3.0))
                .andExpect(jsonPath("$.achieved").value(false));
    }

    @Test
    void cost_withoutGp_assumesNothingOwned() throws Exception {
        when(priceSource.priceOf("Abyssal whip"))
                .thenReturn(new ItemPrice(4151, "Abyssal whip", 1_000_000L));
        Long id = saveGoal(GoalType.ITEM, "Abyssal whip", 1, null);

        mockMvc.perform(get("/api/goals/" + id + "/cost"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gpOwned").value(0))
                .andExpect(jsonPath("$.gpRemaining").value(1_000_000))
                .andExpect(jsonPath("$.hoursRemaining").doesNotExist());
    }

    @Test
    void cost_forSkillGoal_returns400() throws Exception {
        Long id = saveGoal(GoalType.SKILL, "Attack", 99, 50_000);

        mockMvc.perform(get("/api/goals/" + id + "/cost"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void cost_forMissingGoal_returns404() throws Exception {
        mockMvc.perform(get("/api/goals/999999/cost"))
                .andExpect(status().isNotFound());
    }

    @Test
    void cost_forUnknownItem_returns404() throws Exception {
        when(priceSource.priceOf("Nonsense"))
                .thenThrow(new ItemNotFoundException("Item not found: Nonsense"));
        Long id = saveGoal(GoalType.ITEM, "Nonsense", 1, null);

        mockMvc.perform(get("/api/goals/" + id + "/cost"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Item not found: Nonsense"));
    }

    @Test
    void cost_whenPriceServiceIsDown_returns502() throws Exception {
        when(priceSource.priceOf("Abyssal whip"))
                .thenThrow(new PriceException("down"));
        Long id = saveGoal(GoalType.ITEM, "Abyssal whip", 1, null);

        mockMvc.perform(get("/api/goals/" + id + "/cost"))
                .andExpect(status().isBadGateway());
    }
}