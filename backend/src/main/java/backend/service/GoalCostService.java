package backend.service;

import backend.entity.Goal;
import backend.entity.GoalType;
import backend.exception.GoalNotFoundException;
import backend.exception.InvalidGoalException;
import backend.repository.GoalRepository;
import com.osrsplanner.tools.ItemCost;
import com.osrsplanner.tools.ItemCostCalculator;
import com.osrsplanner.tools.ItemPrice;
import com.osrsplanner.tools.PriceSource;
import org.springframework.stereotype.Service;

@Service
public class GoalCostService {

    private final GoalRepository repository;
    private final PriceSource prices;

    public GoalCostService(GoalRepository repository, PriceSource prices) {
        this.repository = repository;
        this.prices = prices;
    }

    public ItemCost cost(Long id, Long gpOwned) {
        Goal goal = repository.findById(id)
                .orElseThrow(() -> new GoalNotFoundException(id));

        if (goal.getType() != GoalType.ITEM) {
            throw new InvalidGoalException("Cost is only available for item goals");
        }

        ItemPrice price = prices.priceOf(goal.getTarget());
        return ItemCostCalculator.itemCost(price, goal.getTargetValue(), gpOwned, goal.getXpPerHour());
    }
}