package backend.dto;

import backend.entity.GoalType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record GoalRequest(
        @NotNull GoalType type,
        @NotBlank String target,
        @Positive int targetValue,
        @Positive Integer xpPerHour,
        @Size(max = 500) String notes,
        Boolean completed) {
}