package mss.workout_backend.progress;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.junit.jupiter.api.Test;

class FitnessScoreServiceTests {
    private final FitnessScoreService fitnessScoreService = new FitnessScoreService();

    @Test
    void calculateReturnsWeightedScore() {
        WorkoutLog first = log(30, Instant.parse("2026-08-10T10:00:00Z"));
        WorkoutLog second = log(45, Instant.parse("2026-08-12T10:00:00Z"));

        var result = fitnessScoreService.calculate(4, List.of(first, second));

        assertEquals(50, result.workoutScore());
        assertEquals(29, result.consistencyScore());
        assertEquals(50, result.activityScore());
        assertEquals(85, result.recoveryScore());
        assertEquals(47, result.fitnessScore());
    }

    private WorkoutLog log(int durationMinutes, Instant completedAt) {
        WorkoutLog log = new WorkoutLog();
        log.setDurationMinutes(durationMinutes);
        log.setCompletedAt(completedAt);
        log.setStartedAt(completedAt.minus(durationMinutes, ChronoUnit.MINUTES));
        return log;
    }
}
