package mss.workout_backend.workout.dto;

import java.time.LocalDate;
import java.util.List;
import mss.workout_backend.profile.FitnessGoal;
import mss.workout_backend.workout.WorkoutPlan;
import mss.workout_backend.workout.WorkoutPlanStatus;

public record WorkoutPlanResponse(
        Long id,
        FitnessGoal goal,
        LocalDate startDate,
        LocalDate endDate,
        WorkoutPlanStatus status,
        List<WorkoutSessionSummaryResponse> sessions
) {
    public static WorkoutPlanResponse from(WorkoutPlan plan, List<WorkoutSessionSummaryResponse> sessions) {
        return new WorkoutPlanResponse(
                plan.getId(),
                plan.getGoal(),
                plan.getStartDate(),
                plan.getEndDate(),
                plan.getStatus(),
                sessions
        );
    }
}
