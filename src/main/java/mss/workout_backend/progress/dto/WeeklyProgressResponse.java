package mss.workout_backend.progress.dto;

import java.time.LocalDate;
import mss.workout_backend.progress.WeeklyScore;

public record WeeklyProgressResponse(
        LocalDate weekStart,
        int fitnessScore,
        int workoutScore,
        int consistencyScore,
        int activityScore,
        int recoveryScore
) {
    public static WeeklyProgressResponse from(WeeklyScore score) {
        return new WeeklyProgressResponse(
                score.getWeekStart(),
                score.getFitnessScore(),
                score.getWorkoutScore(),
                score.getConsistencyScore(),
                score.getActivityScore(),
                score.getRecoveryScore()
        );
    }
}
