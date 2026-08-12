package mss.workout_backend.profile.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import mss.workout_backend.profile.ActivityLevel;
import mss.workout_backend.profile.ExperienceLevel;
import mss.workout_backend.profile.FitnessGoal;
import mss.workout_backend.profile.Profile;

public record ProfileResponse(
        Long id,
        LocalDate birthDate,
        Integer heightCm,
        BigDecimal weightKg,
        ActivityLevel activityLevel,
        ExperienceLevel experienceLevel,
        FitnessGoal goal,
        Integer daysPerWeek,
        Integer sessionMinutes
) {
    public static ProfileResponse from(Profile profile) {
        return new ProfileResponse(
                profile.getId(),
                profile.getBirthDate(),
                profile.getHeightCm(),
                profile.getWeightKg(),
                profile.getActivityLevel(),
                profile.getExperienceLevel(),
                profile.getGoal(),
                profile.getDaysPerWeek(),
                profile.getSessionMinutes()
        );
    }
}
