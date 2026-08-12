package mss.workout_backend.exercise;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    List<Exercise> findByDifficultyAndCategoryInOrderById(
            ExerciseDifficulty difficulty,
            Collection<ExerciseCategory> categories
    );
}
