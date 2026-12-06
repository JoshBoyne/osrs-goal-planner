package backend.service;

import backend.dto.GoalRequest;
import backend.dto.GoalResponse;
import backend.entity.Goal;
import backend.entity.GoalType;
import backend.exception.GoalNotFoundException;
import backend.exception.InvalidGoalException;
import backend.repository.GoalRepository;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GoalService {
    private static final Set<String> SKILLS = Set.of(
            "attack", "defence", "strength", "hitpoints", "ranged", "prayer", "magic",
            "cooking", "woodcutting", "fletching", "fishing", "firemaking", "crafting",
            "smithing", "mining", "herblore", "agility", "thieving", "slayer",
            "farming", "runecraft", "hunter", "construction");

    private final GoalRepository repository;

    public GoalService(GoalRepository repository) {
        this.repository = repository;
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
}