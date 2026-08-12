package mss.workout_backend.workout.dto;

import java.time.LocalDate;
import mss.workout_backend.workout.WorkoutSession;
import mss.workout_backend.workout.WorkoutSessionStatus;
import mss.workout_backend.workout.WorkoutType;

public record WorkoutSessionSummaryResponse(
        Long id,
        LocalDate date,
        String name,
        WorkoutType workoutType,
        Integer duration,
        WorkoutSessionStatus status
) {
    public static WorkoutSessionSummaryResponse from(WorkoutSession session) {
        return new WorkoutSessionSummaryResponse(
                session.getId(),
                session.getScheduledDate(),
                session.getName(),
                session.getWorkoutType(),
                session.getEstimatedMinutes(),
                session.getStatus()
        );
    }
}
