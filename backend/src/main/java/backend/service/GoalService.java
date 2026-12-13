package backend.service;

import backend.dto.GoalRequest;
import backend.dto.GoalResponse;
import backend.entity.Goal;
import backend.entity.GoalType;
import backend.exception.GoalNotFoundException;
import backend.exception.InvalidGoalException;
import backend.repository.GoalRepository;
import com.osrsplanner.tools.GoalProgressCalculator;
import com.osrsplanner.tools.HiscoresException;
import com.osrsplanner.tools.HiscoresSource;
import com.osrsplanner.tools.PlayerStats;
import com.osrsplanner.tools.SkillProgress;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import backend.exception.GoalLimitReachedException;

@Service
public class GoalService {

    @Value("${app.goals.max:200}")
    private long maxGoals;
    private static final Set<String> SKILLS = Set.of(
            "attack", "defence", "strength", "hitpoints", "ranged", "prayer", "magic",
            "cooking", "woodcutting", "fletching", "fishing", "firemaking", "crafting",
            "smithing", "mining", "herblore", "agility", "thieving", "slayer",
            "farming", "runecraft", "hunter", "construction");

    private final GoalRepository repository;
    private final HiscoresSource hiscores;

    public GoalService(GoalRepository repository, HiscoresSource hiscores) {
        this.repository = repository;
        this.hiscores = hiscores;
    }

    @Transactional(readOnly = true)
    public List<GoalResponse> findAll() {
        return repository.findAll().stream().map(GoalResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public GoalResponse findById(Long id) {
        return GoalResponse.from(getGoal(id));
    }

    @Transactional
    public GoalResponse create(GoalRequest request) {
        if (repository.count() >= maxGoals) {
            throw new GoalLimitReachedException(maxGoals);
        }
        Goal goal = new Goal();
        apply(goal, request);
        return GoalResponse.from(repository.save(goal));
    }

    @Transactional
    public GoalResponse update(Long id, GoalRequest request) {
        Goal goal = getGoal(id);
        apply(goal, request);
        return GoalResponse.from(repository.save(goal));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new GoalNotFoundException(id);
        }
        repository.deleteById(id);
    }

    //how far a given player is from this goal - using the osrs-tools library
    @Transactional(readOnly = true)
    public SkillProgress progress(Long id, String player) {
        Goal goal = getGoal(id);
        if (goal.getType() != GoalType.SKILL) {
            throw new InvalidGoalException("Progress is only available for skill goals right now");
        }
        PlayerStats stats = hiscores.fetch(player);
        try {
            return GoalProgressCalculator.skillProgress(
                    stats, goal.getTarget(), goal.getTargetValue(), goal.getXpPerHour());
        } catch (IllegalArgumentException e) {
            throw new HiscoresException("The hiscores have no data for skill " + goal.getTarget(), e);
        }
    }

    private Goal getGoal(Long id) {
        return repository.findById(id).orElseThrow(() -> new GoalNotFoundException(id));
    }

    private void apply(Goal goal, GoalRequest request) {
        validate(request);
        goal.setType(request.type());
        goal.setTarget(request.target().trim());
        goal.setTargetValue(request.targetValue());
        goal.setXpPerHour(request.xpPerHour());
        goal.setNotes(request.notes());
        goal.setCompleted(Boolean.TRUE.equals(request.completed()));
    }

    //rules that depend on more than just one field so annotations cant express them
    private void validate(GoalRequest request) {
        if (request.type() == GoalType.SKILL) {
            if (!SKILLS.contains(request.target().trim().toLowerCase())) {
                throw new InvalidGoalException("Unknown skill: " + request.target());
            }
            if (request.targetValue() < 1 || request.targetValue() > 99) {
                throw new InvalidGoalException("Skill level must be between 1 and 99");
            }
        }
    }

    @Transactional(readOnly = true)
    public List<GoalResponse> search(GoalType type, Boolean completed) {
        List<Goal> goals;
        if (type != null && completed != null) {
            goals = repository.findByTypeAndCompleted(type, completed);
        } else if (type != null) {
            goals = repository.findByType(type);
        } else if (completed != null) {
            goals = repository.findByCompleted(completed);
        } else {
            return findAll();
        }
        return goals.stream().map(GoalResponse::from).toList();
    }
}