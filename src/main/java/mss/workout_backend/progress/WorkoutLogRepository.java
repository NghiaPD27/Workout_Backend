package mss.workout_backend.progress;

import java.time.Instant;
import java.util.List;
import mss.workout_backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutLogRepository extends JpaRepository<WorkoutLog, Long> {
    List<WorkoutLog> findByUserAndCompletedAtBetweenOrderByCompletedAtDesc(
            User user,
            Instant from,
            Instant to
    );
}
