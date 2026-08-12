package mss.workout_backend.workout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import mss.workout_backend.profile.ActivityLevel;
import mss.workout_backend.profile.ExperienceLevel;
import mss.workout_backend.profile.FitnessGoal;
import mss.workout_backend.profile.Profile;
import org.junit.jupiter.api.Test;

class WorkoutPlanGeneratorServiceTests {
    private final WorkoutPlanGeneratorService generatorService = new WorkoutPlanGeneratorService();

    @Test
    void beginnerThreeDayImproveFitnessUsesFullBodyCardioFullBody() {
        Profile profile = profile(3, FitnessGoal.IMPROVE_FITNESS, ExperienceLevel.BEGINNER, 30);

        var split = generatorService.determineWeeklySplit(profile);
        var offsets = generatorService.determineDayOffsets(profile.getDaysPerWeek());

        assertEquals(
                java.util.List.of(WorkoutType.FULL_BODY, WorkoutType.CARDIO, WorkoutType.FULL_BODY),
                split
        );
        assertEquals(java.util.List.of(0, 2, 5), offsets);
    }

    @Test
    void beginnerFourDayBuildMuscleUsesUpperLowerCoreFullBody() {
        Profile profile = profile(4, FitnessGoal.BUILD_MUSCLE, ExperienceLevel.BEGINNER, 30);

        var split = generatorService.determineWeeklySplit(profile);

        assertEquals(
                java.util.List.of(WorkoutType.UPPER, WorkoutType.LOWER, WorkoutType.CORE, WorkoutType.FULL_BODY),
                split
        );
    }

    @Test
    void targetExerciseCountScalesWithSessionMinutes() {
        assertEquals(4, generatorService.targetExerciseCount(
                profile(3, FitnessGoal.IMPROVE_FITNESS, ExperienceLevel.BEGINNER, 20),
                WorkoutType.FULL_BODY
        ));
        assertEquals(5, generatorService.targetExerciseCount(
                profile(3, FitnessGoal.IMPROVE_FITNESS, ExperienceLevel.BEGINNER, 30),
                WorkoutType.FULL_BODY
        ));
    }

    private Profile profile(
            int daysPerWeek,
            FitnessGoal goal,
            ExperienceLevel experienceLevel,
            int sessionMinutes
    ) {
        Profile profile = new Profile();
        profile.setHeightCm(170);
        profile.setWeightKg(BigDecimal.valueOf(65));
        profile.setActivityLevel(ActivityLevel.LOW);
        profile.setExperienceLevel(experienceLevel);
        profile.setGoal(goal);
        profile.setDaysPerWeek(daysPerWeek);
        profile.setSessionMinutes(sessionMinutes);
        return profile;
    }
}
