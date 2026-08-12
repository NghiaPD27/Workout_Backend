package mss.workout_backend.workout.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record GenerateWorkoutPlanRequest(
        @NotNull(message = "Start date is required")
        LocalDate startDate
) {
}
