package backend.controller;

import backend.service.GoalCostService;
import com.osrsplanner.tools.ItemCost;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/goals")
public class GoalCostController {

    private final GoalCostService service;

    public GoalCostController(GoalCostService service) {
        this.service = service;
    }

    @GetMapping("/{id}/cost")
    public ItemCost cost(@PathVariable Long id, @RequestParam(required = false) Long gp) {
        return service.cost(id, gp);
    }
}