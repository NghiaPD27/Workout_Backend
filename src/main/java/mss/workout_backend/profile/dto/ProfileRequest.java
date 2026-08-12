package mss.workout_backend.profile.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import mss.workout_backend.profile.ActivityLevel;
import mss.workout_backend.profile.ExperienceLevel;
import mss.workout_backend.profile.FitnessGoal;

public record ProfileRequest(
        LocalDate birthDate,

        @NotNull(message = "Height is required")
        @Min(value = 80, message = "Height must be at least 80 cm")
        @Max(value = 250, message = "Height must be at most 250 cm")
        Integer heightCm,

        @NotNull(message = "Weight is required")
        @DecimalMin(value = "20.0", message = "Weight must be at least 20 kg")
        @DecimalMax(value = "300.0", message = "Weight must be at most 300 kg")
        BigDecimal weightKg,

        @NotNull(message = "Activity level is required")
        ActivityLevel activityLevel,

        @NotNull(message = "Experience level is required")
        ExperienceLevel experienceLevel,

        @NotNull(message = "Goal is required")
        FitnessGoal goal,

        @NotNull(message = "Days per week is required")
        @Min(value = 1, message = "Days per week must be at least 1")
        @Max(value = 7, message = "Days per week must be at most 7")
        Integer daysPerWeek,

        @NotNull(message = "Session minutes is required")
        @Min(value = 10, message = "Session minutes must be at least 10")
        @Max(value = 180, message = "Session minutes must be at most 180")
        Integer sessionMinutes
) {
}
