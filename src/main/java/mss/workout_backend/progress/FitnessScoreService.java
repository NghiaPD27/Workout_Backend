package mss.workout_backend.progress;

import java.util.List;
import mss.workout_backend.progress.dto.FitnessScoreResult;
import org.springframework.stereotype.Service;

@Service
public class FitnessScoreService {
    public FitnessScoreResult calculate(long plannedWorkouts, List<WorkoutLog> logs) {
        long completedWorkouts = logs.size();
        int totalMinutes = logs.stream()
                .mapToInt(WorkoutLog::getDurationMinutes)
                .sum();

        int workoutScore = plannedWorkouts == 0
                ? 0
                : clamp(Math.round((completedWorkouts * 100.0f) / plannedWorkouts));
        int consistencyScore = clamp(Math.round((uniqueWorkoutDays(logs) * 100.0f) / 7));
        int activityScore = clamp(Math.round((totalMinutes * 100.0f) / 150));
        int recoveryScore = calculateRecoveryScore(logs);

        int fitnessScore = clamp(Math.round(
                workoutScore * 0.40f
                        + consistencyScore * 0.30f
                        + activityScore * 0.20f
                        + recoveryScore * 0.10f
        ));

        return new FitnessScoreResult(
                fitnessScore,
                workoutScore,
                consistencyScore,
                activityScore,
                recoveryScore
        );
    }

    private int uniqueWorkoutDays(List<WorkoutLog> logs) {
        return (int) logs.stream()
                .map(log -> log.getCompletedAt().atZone(java.time.ZoneOffset.UTC).toLocalDate())
                .distinct()
                .count();
    }

    private int calculateRecoveryScore(List<WorkoutLog> logs) {
        if (logs.size() <= 1) {
            return logs.isEmpty() ? 0 : 80;
        }
        return uniqueWorkoutDays(logs) >= 6 ? 65 : 85;
    }

    private int clamp(float value) {
        return Math.max(0, Math.min(100, Math.round(value)));
    }
}
