package mss.workout_backend.workout;

import jakarta.validation.Valid;
import mss.workout_backend.workout.dto.CompleteWorkoutSessionRequest;
import mss.workout_backend.workout.dto.WorkoutSessionDetailResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workout-sessions")
public class WorkoutSessionController {
    private final WorkoutService workoutService;

    public WorkoutSessionController(WorkoutService workoutService) {
        this.workoutService = workoutService;
    }

    @GetMapping("/{id}")
    public WorkoutSessionDetailResponse getSession(@PathVariable Long id) {
        return workoutService.getSessionDetail(id);
    }

    @PostMapping("/{id}/complete")
    public WorkoutSessionDetailResponse completeSession(
            @PathVariable Long id,
            @Valid @RequestBody CompleteWorkoutSessionRequest request
    ) {
        return workoutService.completeSession(id, request);
    }
}
