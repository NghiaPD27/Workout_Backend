package mss.workout_backend.workout;

import java.time.LocalDate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import mss.workout_backend.common.exception.BadRequestException;
import mss.workout_backend.common.exception.ResourceNotFoundException;
import mss.workout_backend.exercise.Exercise;
import mss.workout_backend.exercise.ExerciseCategory;
import mss.workout_backend.exercise.ExerciseDifficulty;
import mss.workout_backend.exercise.ExerciseRepository;
import mss.workout_backend.profile.ExperienceLevel;
import mss.workout_backend.profile.Profile;
import mss.workout_backend.profile.ProfileRepository;
import mss.workout_backend.progress.WorkoutLog;
import mss.workout_backend.progress.WorkoutLogRepository;
import mss.workout_backend.security.CurrentUserService;
import mss.workout_backend.user.User;
import mss.workout_backend.workout.dto.CompleteWorkoutSessionRequest;
import mss.workout_backend.workout.dto.GenerateWorkoutPlanRequest;
import mss.workout_backend.workout.dto.WorkoutPlanResponse;
import mss.workout_backend.workout.dto.WorkoutSessionDetailResponse;
import mss.workout_backend.workout.dto.WorkoutSessionExerciseResponse;
import mss.workout_backend.workout.dto.WorkoutSessionSummaryResponse;
import mss.workout_backend.workout.repository.WorkoutPlanRepository;
import mss.workout_backend.workout.repository.WorkoutSessionExerciseRepository;
import mss.workout_backend.workout.repository.WorkoutSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkoutService {
    private final CurrentUserService currentUserService;
    private final ProfileRepository profileRepository;
    private final WorkoutPlanRepository workoutPlanRepository;
    private final WorkoutSessionRepository workoutSessionRepository;
    private final WorkoutSessionExerciseRepository workoutSessionExerciseRepository;
    private final ExerciseRepository exerciseRepository;
    private final WorkoutPlanGeneratorService generatorService;
    private final WorkoutLogRepository workoutLogRepository;

    public WorkoutService(
            CurrentUserService currentUserService,
            ProfileRepository profileRepository,
            WorkoutPlanRepository workoutPlanRepository,
            WorkoutSessionRepository workoutSessionRepository,
            WorkoutSessionExerciseRepository workoutSessionExerciseRepository,
            ExerciseRepository exerciseRepository,
            WorkoutPlanGeneratorService generatorService,
            WorkoutLogRepository workoutLogRepository
    ) {
        this.currentUserService = currentUserService;
        this.profileRepository = profileRepository;
        this.workoutPlanRepository = workoutPlanRepository;
        this.workoutSessionRepository = workoutSessionRepository;
        this.workoutSessionExerciseRepository = workoutSessionExerciseRepository;
        this.exerciseRepository = exerciseRepository;
        this.generatorService = generatorService;
        this.workoutLogRepository = workoutLogRepository;
    }

    @Transactional
    public WorkoutPlanResponse generatePlan(GenerateWorkoutPlanRequest request) {
        User user = currentUserService.getCurrentUser();
        Profile profile = profileRepository.findByUser(user)
                .orElseThrow(() -> new BadRequestException("Profile is required before generating a workout plan"));

        workoutPlanRepository.findByUserAndStatus(user, WorkoutPlanStatus.ACTIVE)
                .forEach(plan -> plan.setStatus(WorkoutPlanStatus.CANCELLED));

        WorkoutPlan plan = new WorkoutPlan();
        plan.setUser(user);
        plan.setGoal(profile.getGoal());
        plan.setStartDate(request.startDate());
        plan.setEndDate(request.startDate().plusDays(6));
        plan.setStatus(WorkoutPlanStatus.ACTIVE);
        WorkoutPlan savedPlan = workoutPlanRepository.save(plan);

        List<WorkoutSession> sessions = createSessions(savedPlan, profile, request.startDate());
        return toResponse(savedPlan, sessions);
    }

    @Transactional(readOnly = true)
    public WorkoutPlanResponse getCurrentPlan() {
        User user = currentUserService.getCurrentUser();
        WorkoutPlan plan = workoutPlanRepository
                .findFirstByUserAndStatusOrderByCreatedAtDesc(user, WorkoutPlanStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Active workout plan was not found"));
        List<WorkoutSession> sessions = workoutSessionRepository.findByWorkoutPlanOrderByScheduledDateAsc(plan);
        return toResponse(plan, sessions);
    }

    @Transactional(readOnly = true)
    public WorkoutSessionDetailResponse getSessionDetail(Long sessionId) {
        User user = currentUserService.getCurrentUser();
        WorkoutSession session = findOwnedSession(sessionId, user);
        return toDetailResponse(session);
    }

    @Transactional
    public WorkoutSessionDetailResponse completeSession(Long sessionId, CompleteWorkoutSessionRequest request) {
        User user = currentUserService.getCurrentUser();
        WorkoutSession session = findOwnedSession(sessionId, user);

        Instant completedAt = Instant.now();
        session.setStatus(WorkoutSessionStatus.COMPLETED);
        session.setCompletedAt(completedAt);

        WorkoutLog log = new WorkoutLog();
        log.setUser(user);
        log.setWorkoutSession(session);
        log.setStartedAt(completedAt.minusSeconds(request.durationMinutes() * 60L));
        log.setCompletedAt(completedAt);
        log.setDurationMinutes(request.durationMinutes());
        workoutLogRepository.save(log);

        return toDetailResponse(session);
    }

    private List<WorkoutSession> createSessions(WorkoutPlan plan, Profile profile, LocalDate startDate) {
        List<WorkoutType> split = generatorService.determineWeeklySplit(profile);
        List<Integer> offsets = generatorService.determineDayOffsets(profile.getDaysPerWeek());
        List<WorkoutSession> savedSessions = new ArrayList<>();

        for (int index = 0; index < split.size(); index++) {
            WorkoutType type = split.get(index);
            WorkoutSession session = new WorkoutSession();
            session.setWorkoutPlan(plan);
            session.setWorkoutType(type);
            session.setName(displayName(type));
            session.setScheduledDate(startDate.plusDays(offsets.get(index)));
            session.setEstimatedMinutes(profile.getSessionMinutes());
            session.setStatus(WorkoutSessionStatus.PLANNED);

            WorkoutSession savedSession = workoutSessionRepository.save(session);
            attachExercises(savedSession, profile, type);
            savedSessions.add(savedSession);
        }

        return savedSessions;
    }

    private void attachExercises(WorkoutSession session, Profile profile, WorkoutType type) {
        List<Exercise> exercises = selectExercises(profile, type);
        for (int index = 0; index < exercises.size(); index++) {
            Exercise exercise = exercises.get(index);
            WorkoutSessionExercise sessionExercise = new WorkoutSessionExercise();
            sessionExercise.setWorkoutSession(session);
            sessionExercise.setExercise(exercise);
            sessionExercise.setSets(exercise.getDefaultSets());
            sessionExercise.setReps(exercise.getDefaultReps());
            sessionExercise.setDurationSeconds(exercise.getDefaultDurationSeconds());
            sessionExercise.setOrderIndex(index + 1);
            workoutSessionExerciseRepository.save(sessionExercise);
        }
    }

    private List<Exercise> selectExercises(Profile profile, WorkoutType type) {
        ExerciseDifficulty difficulty = mapDifficulty(profile.getExperienceLevel());
        List<ExerciseCategory> categories = categoriesFor(type);
        List<Exercise> exercises = exerciseRepository.findByDifficultyAndCategoryInOrderById(difficulty, categories);
        if (exercises.isEmpty() && difficulty != ExerciseDifficulty.BEGINNER) {
            exercises = exerciseRepository.findByDifficultyAndCategoryInOrderById(ExerciseDifficulty.BEGINNER, categories);
        }
        if (exercises.isEmpty()) {
            throw new BadRequestException("No exercises are available for " + type);
        }

        int targetCount = Math.min(generatorService.targetExerciseCount(profile, type), exercises.size());
        return exercises.subList(0, targetCount);
    }

    private ExerciseDifficulty mapDifficulty(ExperienceLevel experienceLevel) {
        return switch (experienceLevel) {
            case BEGINNER -> ExerciseDifficulty.BEGINNER;
            case INTERMEDIATE -> ExerciseDifficulty.INTERMEDIATE;
            case ADVANCED -> ExerciseDifficulty.ADVANCED;
        };
    }

    private List<ExerciseCategory> categoriesFor(WorkoutType type) {
        return switch (type) {
            case UPPER -> List.of(ExerciseCategory.UPPER, ExerciseCategory.CORE);
            case LOWER -> List.of(ExerciseCategory.LOWER, ExerciseCategory.CORE);
            case CORE -> List.of(ExerciseCategory.CORE, ExerciseCategory.MOBILITY);
            case FULL_BODY -> List.of(
                    ExerciseCategory.FULL_BODY,
                    ExerciseCategory.LOWER,
                    ExerciseCategory.UPPER,
                    ExerciseCategory.CORE
            );
            case CARDIO -> List.of(ExerciseCategory.CARDIO, ExerciseCategory.FULL_BODY);
            case MOBILITY -> List.of(ExerciseCategory.MOBILITY, ExerciseCategory.CORE);
        };
    }

    private String displayName(WorkoutType type) {
        return switch (type) {
            case UPPER -> "Upper Body";
            case LOWER -> "Lower Body";
            case CORE -> "Core";
            case FULL_BODY -> "Full Body";
            case CARDIO -> "Cardio";
            case MOBILITY -> "Mobility";
        };
    }

    private WorkoutPlanResponse toResponse(WorkoutPlan plan, List<WorkoutSession> sessions) {
        List<WorkoutSessionSummaryResponse> sessionResponses = sessions.stream()
                .map(WorkoutSessionSummaryResponse::from)
                .toList();
        return WorkoutPlanResponse.from(plan, sessionResponses);
    }

    private WorkoutSession findOwnedSession(Long sessionId, User user) {
        WorkoutSession session = workoutSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Workout session was not found"));

        if (!session.getWorkoutPlan().getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Workout session was not found");
        }

        return session;
    }

    private WorkoutSessionDetailResponse toDetailResponse(WorkoutSession session) {
        List<WorkoutSessionExerciseResponse> exercises = workoutSessionExerciseRepository
                .findByWorkoutSessionOrderByOrderIndexAsc(session)
                .stream()
                .map(WorkoutSessionExerciseResponse::from)
                .toList();
        return WorkoutSessionDetailResponse.from(session, exercises);
    }
}
