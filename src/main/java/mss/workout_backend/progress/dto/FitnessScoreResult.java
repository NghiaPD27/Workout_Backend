package mss.workout_backend.progress.dto;

public record FitnessScoreResult(
        int fitnessScore,
        int workoutScore,
        int consistencyScore,
        int activityScore,
        int recoveryScore
) {
}
