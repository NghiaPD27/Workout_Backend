package mss.workout_backend.progress;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import mss.workout_backend.auth.AuthService;
import mss.workout_backend.auth.dto.RegisterRequest;
import mss.workout_backend.exercise.Exercise;
import mss.workout_backend.exercise.ExerciseCategory;
import mss.workout_backend.exercise.ExerciseDifficulty;
import mss.workout_backend.exercise.ExerciseRepository;
import mss.workout_backend.profile.ActivityLevel;
import mss.workout_backend.profile.ExperienceLevel;
import mss.workout_backend.profile.FitnessGoal;
import mss.workout_backend.profile.ProfileRepository;
import mss.workout_backend.profile.ProfileService;
import mss.workout_backend.profile.dto.ProfileRequest;
import mss.workout_backend.user.UserRepository;
import mss.workout_backend.workout.WorkoutService;
import mss.workout_backend.workout.dto.CompleteWorkoutSessionRequest;
import mss.workout_backend.workout.dto.GenerateWorkoutPlanRequest;
import mss.workout_backend.workout.repository.WorkoutPlanRepository;
import mss.workout_backend.workout.repository.WorkoutSessionExerciseRepository;
import mss.workout_backend.workout.repository.WorkoutSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@SpringBootTest
class ProgressServiceTests {
    @Autowired
    private AuthService authService;

    @Autowired
    private ProfileService profileService;

    @Autowired
    private WorkoutService workoutService;

    @Autowired
    private ProgressService progressService;

    @Autowired
    private WeeklyScoreRepository weeklyScoreRepository;

    @Autowired
    private WorkoutLogRepository workoutLogRepository;

    @Autowired
    private WorkoutSessionExerciseRepository workoutSessionExerciseRepository;

    @Autowired
    private WorkoutSessionRepository workoutSessionRepository;

    @Autowired
    private WorkoutPlanRepository workoutPlanRepository;

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        weeklyScoreRepository.deleteAll();
        workoutLogRepository.deleteAll();
        workoutSessionExerciseRepository.deleteAll();
        workoutSessionRepository.deleteAll();
        workoutPlanRepository.deleteAll();
        exerciseRepository.deleteAll();
        profileRepository.deleteAll();
        userRepository.deleteAll();

        seedExercises();
        authService.register(new RegisterRequest("Nghia", "example@gmail.com", "password123"));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("example@gmail.com", null)
        );
        profileService.upsertCurrentProfile(new ProfileRequest(
                LocalDate.of(2000, 1, 1),
                170,
                BigDecimal.valueOf(65),
                ActivityLevel.LOW,
                ExperienceLevel.BEGINNER,
                FitnessGoal.IMPROVE_FITNESS,
                3,
                30
        ));
    }

    @Test
    void summaryReflectsCompletedWorkoutAndSavesWeeklyScore() {
        LocalDate weekStart = LocalDate.now(ZoneOffset.UTC)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        var plan = workoutService.generatePlan(new GenerateWorkoutPlanRequest(weekStart));
        workoutService.completeSession(plan.sessions().getFirst().id(), new CompleteWorkoutSessionRequest(28));

        var summary = progressService.getSummary();

        assertEquals(1, summary.completedWorkouts());
        assertEquals(3, summary.plannedWorkouts());
        assertEquals(28, summary.totalWorkoutMinutes());
        assertTrue(summary.fitnessScore() > 0);
        assertEquals(1, weeklyScoreRepository.findAll().size());
    }

    @Test
    void weeklyProgressIncludesCurrentWeekScore() {
        LocalDate weekStart = LocalDate.now(ZoneOffset.UTC)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        var plan = workoutService.generatePlan(new GenerateWorkoutPlanRequest(weekStart));
        workoutService.completeSession(plan.sessions().getFirst().id(), new CompleteWorkoutSessionRequest(28));

        var weekly = progressService.getWeeklyProgress(8);

        assertEquals(1, weekly.size());
        assertEquals(weekStart, weekly.getFirst().weekStart());
        assertTrue(weekly.getFirst().fitnessScore() > 0);
    }

    private void seedExercises() {
        for (ExerciseCategory category : ExerciseCategory.values()) {
            for (int index = 1; index <= 5; index++) {
                Exercise exercise = new Exercise();
                exercise.setName(category.name() + " " + index);
                exercise.setCategory(category);
                exercise.setDifficulty(ExerciseDifficulty.BEGINNER);
                exercise.setEquipment("NONE");
                exercise.setDefaultSets(3);
                exercise.setDefaultReps(10);
                exerciseRepository.save(exercise);
            }
        }
    }
}
