package mss.workout_backend.workout.repository;

import java.util.List;
import java.util.Optional;
import mss.workout_backend.user.User;
import mss.workout_backend.workout.WorkoutPlan;
import mss.workout_backend.workout.WorkoutPlanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, Long> {
    Optional<WorkoutPlan> findFirstByUserAndStatusOrderByCreatedAtDesc(User user, WorkoutPlanStatus status);

    List<WorkoutPlan> findByUserAndStatus(User user, WorkoutPlanStatus status);
}
