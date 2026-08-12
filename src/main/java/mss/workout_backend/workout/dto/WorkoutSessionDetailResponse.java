package mss.workout_backend.workout.dto;

import java.time.LocalDate;
import java.util.List;
import mss.workout_backend.workout.WorkoutSession;
import mss.workout_backend.workout.WorkoutSessionStatus;
import mss.workout_backend.workout.WorkoutType;

public record WorkoutSessionDetailResponse(
        Long id,
        String name,
        WorkoutType workoutType,
        LocalDate date,
        Integer estimatedMinutes,
        WorkoutSessionStatus status,
        List<WorkoutSessionExerciseResponse> exercises
) {
    public static WorkoutSessionDetailResponse from(
            WorkoutSession session,
            List<WorkoutSessionExerciseResponse> exercises
    ) {
        return new WorkoutSessionDetailResponse(
                session.getId(),
                session.getName(),
                session.getWorkoutType(),
                session.getScheduledDate(),
                session.getEstimatedMinutes(),
                session.getStatus(),
                exercises
        );
    }
}
