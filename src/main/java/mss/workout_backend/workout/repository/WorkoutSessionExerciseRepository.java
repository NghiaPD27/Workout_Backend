package mss.workout_backend.workout.repository;

import java.util.List;
import mss.workout_backend.workout.WorkoutSession;
import mss.workout_backend.workout.WorkoutSessionExercise;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutSessionExerciseRepository extends JpaRepository<WorkoutSessionExercise, Long> {
    List<WorkoutSessionExercise> findByWorkoutSessionOrderByOrderIndexAsc(WorkoutSession workoutSession);
}
