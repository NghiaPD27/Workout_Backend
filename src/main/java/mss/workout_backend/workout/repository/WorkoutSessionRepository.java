package mss.workout_backend.workout.repository;

import java.util.List;
import java.time.LocalDate;
import mss.workout_backend.workout.WorkoutPlan;
import mss.workout_backend.workout.WorkoutSession;
import mss.workout_backend.workout.WorkoutSessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {
    List<WorkoutSession> findByWorkoutPlanOrderByScheduledDateAsc(WorkoutPlan workoutPlan);

    long countByWorkoutPlanAndStatus(WorkoutPlan workoutPlan, WorkoutSessionStatus status);

    long countByWorkoutPlanAndScheduledDateBetween(WorkoutPlan workoutPlan, LocalDate from, LocalDate to);
}
