package mss.workout_backend.workout.repository;

import java.util.List;
import mss.workout_backend.workout.WorkoutPlan;
import mss.workout_backend.workout.WorkoutSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {
    List<WorkoutSession> findByWorkoutPlanOrderByScheduledDateAsc(WorkoutPlan workoutPlan);
}
