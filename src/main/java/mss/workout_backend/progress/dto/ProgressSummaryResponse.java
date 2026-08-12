package mss.workout_backend.progress.dto;

public record ProgressSummaryResponse(
        int fitnessScore,
        int previousFitnessScore,
        int workoutScore,
        int consistencyScore,
        int activityScore,
        int recoveryScore,
        long completedWorkouts,
        long plannedWorkouts,
        int totalWorkoutMinutes,
        int currentStreak
) {
}
