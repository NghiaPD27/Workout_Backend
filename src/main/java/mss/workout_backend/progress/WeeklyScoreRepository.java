package mss.workout_backend.progress;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import mss.workout_backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeeklyScoreRepository extends JpaRepository<WeeklyScore, Long> {
    Optional<WeeklyScore> findByUserAndWeekStart(User user, LocalDate weekStart);

    Optional<WeeklyScore> findFirstByUserAndWeekStartBeforeOrderByWeekStartDesc(User user, LocalDate weekStart);

    List<WeeklyScore> findByUserAndWeekStartBetweenOrderByWeekStartAsc(
            User user,
            LocalDate from,
            LocalDate to
    );
}
