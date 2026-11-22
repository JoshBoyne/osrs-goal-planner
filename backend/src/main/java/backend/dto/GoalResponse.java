package backend.dto;

import backend.entity.Goal;
import backend.entity.GoalType;

import java.time.Instant;

public record GoalResponse(Long id, GoalType type, String target, int targetValue, Integer xpPerHour,
                           String notes, boolean completed, Instant createdAt) {
    public static GoalResponse from (Goal goal){
        return new GoalResponse(
                goal.getId(),
                goal.getType(),
                goal.getTarget(),
                goal.getTargetValue(),
                goal.getXpPerHour(),
                goal.getNotes(),
                goal.isCompleted(),
                goal.getCreatedAt());
    }

}
