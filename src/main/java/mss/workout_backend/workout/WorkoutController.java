package mss.workout_backend.workout;

import jakarta.validation.Valid;
import mss.workout_backend.workout.dto.GenerateWorkoutPlanRequest;
import mss.workout_backend.workout.dto.WorkoutPlanResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workout-plans")
public class WorkoutController {
    private final WorkoutService workoutService;

    public WorkoutController(WorkoutService workoutService) {
        this.workoutService = workoutService;
    }

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public WorkoutPlanResponse generate(@Valid @RequestBody GenerateWorkoutPlanRequest request) {
        return workoutService.generatePlan(request);
    }

    @GetMapping("/current")
    public WorkoutPlanResponse current() {
        return workoutService.getCurrentPlan();
    }
}
