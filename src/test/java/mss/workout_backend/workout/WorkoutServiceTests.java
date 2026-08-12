package mss.workout_backend.workout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import mss.workout_backend.auth.AuthService;
import mss.workout_backend.auth.dto.RegisterRequest;
import mss.workout_backend.exercise.Exercise;
import mss.workout_backend.exercise.ExerciseCategory;
import mss.workout_backend.exercise.ExerciseDifficulty;
import mss.workout_backend.exercise.ExerciseRepository;
import mss.workout_backend.profile.ActivityLevel;
import mss.workout_backend.profile.ExperienceLevel;
import mss.workout_backend.profile.FitnessGoal;
import mss.workout_backend.profile.ProfileService;
import mss.workout_backend.profile.ProfileRepository;
import mss.workout_backend.profile.dto.ProfileRequest;
import mss.workout_backend.progress.WorkoutLogRepository;
import mss.workout_backend.progress.WeeklyScoreRepository;
import mss.workout_backend.user.UserRepository;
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
class WorkoutServiceTests {
    @Autowired
    private AuthService authService;

    @Autowired
    private ProfileService profileService;

    @Autowired
    private WorkoutService workoutService;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private WorkoutPlanRepository workoutPlanRepository;

    @Autowired
    private WorkoutSessionRepository workoutSessionRepository;

    @Autowired
    private WorkoutSessionExerciseRepository workoutSessionExerciseRepository;

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Autowired
    private WorkoutLogRepository workoutLogRepository;

    @Autowired
    private WeeklyScoreRepository weeklyScoreRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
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
    void generatePlanCreatesThreeSessionsForCurrentUser() {
        var response = workoutService.generatePlan(
                new GenerateWorkoutPlanRequest(LocalDate.of(2026, 8, 17))
        );

        assertEquals(FitnessGoal.IMPROVE_FITNESS, response.goal());
        assertEquals(LocalDate.of(2026, 8, 17), response.startDate());
        assertEquals(LocalDate.of(2026, 8, 23), response.endDate());
        assertEquals(3, response.sessions().size());
        assertEquals(WorkoutType.FULL_BODY, response.sessions().get(0).workoutType());
        assertEquals(LocalDate.of(2026, 8, 19), response.sessions().get(1).date());
        assertEquals(WorkoutType.CARDIO, response.sessions().get(1).workoutType());
        assertEquals(3, workoutSessionRepository.findAll().size());
        assertEquals(14, workoutSessionExerciseRepository.findAll().size());
    }

    @Test
    void currentPlanReturnsLatestActivePlan() {
        workoutService.generatePlan(new GenerateWorkoutPlanRequest(LocalDate.of(2026, 8, 17)));

        var response = workoutService.getCurrentPlan();

        assertEquals(WorkoutPlanStatus.ACTIVE, response.status());
        assertEquals(3, response.sessions().size());
    }

    @Test
    void sessionDetailReturnsExercisesForOwnedSession() {
        var plan = workoutService.generatePlan(new GenerateWorkoutPlanRequest(LocalDate.of(2026, 8, 17)));
        Long sessionId = plan.sessions().getFirst().id();

        var detail = workoutService.getSessionDetail(sessionId);

        assertEquals(sessionId, detail.id());
        assertEquals(WorkoutSessionStatus.PLANNED, detail.status());
        assertEquals(5, detail.exercises().size());
    }

    @Test
    void completeSessionUpdatesStatusAndCreatesWorkoutLog() {
        var plan = workoutService.generatePlan(new GenerateWorkoutPlanRequest(LocalDate.of(2026, 8, 17)));
        Long sessionId = plan.sessions().getFirst().id();

        var detail = workoutService.completeSession(sessionId, new CompleteWorkoutSessionRequest(28));

        assertEquals(WorkoutSessionStatus.COMPLETED, detail.status());
        assertEquals(1, workoutLogRepository.findAll().size());
        assertEquals(28, workoutLogRepository.findAll().getFirst().getDurationMinutes());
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
