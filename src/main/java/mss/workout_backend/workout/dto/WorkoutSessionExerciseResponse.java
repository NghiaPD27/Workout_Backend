package mss.workout_backend.workout.dto;

import mss.workout_backend.workout.WorkoutSessionExercise;

public record WorkoutSessionExerciseResponse(
        Long id,
        Long exerciseId,
        String name,
        Integer sets,
        Integer reps,
        Integer durationSeconds,
        Integer orderIndex
) {
    public static WorkoutSessionExerciseResponse from(WorkoutSessionExercise item) {
        return new WorkoutSessionExerciseResponse(
                item.getId(),
                item.getExercise().getId(),
                item.getExercise().getName(),
                item.getSets(),
                item.getReps(),
                item.getDurationSeconds(),
                item.getOrderIndex()
        );
    }
}
