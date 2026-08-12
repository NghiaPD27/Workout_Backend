package mss.workout_backend.progress;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import mss.workout_backend.progress.dto.FitnessScoreResult;
import mss.workout_backend.progress.dto.ProgressSummaryResponse;
import mss.workout_backend.progress.dto.WeeklyProgressResponse;
import mss.workout_backend.security.CurrentUserService;
import mss.workout_backend.user.User;
import mss.workout_backend.workout.WorkoutPlan;
import mss.workout_backend.workout.WorkoutPlanStatus;
import mss.workout_backend.workout.WorkoutSessionStatus;
import mss.workout_backend.workout.repository.WorkoutPlanRepository;
import mss.workout_backend.workout.repository.WorkoutSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgressService {
    private final CurrentUserService currentUserService;
    private final WorkoutLogRepository workoutLogRepository;
    private final WeeklyScoreRepository weeklyScoreRepository;
    private final WorkoutPlanRepository workoutPlanRepository;
    private final WorkoutSessionRepository workoutSessionRepository;
    private final FitnessScoreService fitnessScoreService;

    public ProgressService(
            CurrentUserService currentUserService,
            WorkoutLogRepository workoutLogRepository,
            WeeklyScoreRepository weeklyScoreRepository,
            WorkoutPlanRepository workoutPlanRepository,
            WorkoutSessionRepository workoutSessionRepository,
            FitnessScoreService fitnessScoreService
    ) {
        this.currentUserService = currentUserService;
        this.workoutLogRepository = workoutLogRepository;
        this.weeklyScoreRepository = weeklyScoreRepository;
        this.workoutPlanRepository = workoutPlanRepository;
        this.workoutSessionRepository = workoutSessionRepository;
        this.fitnessScoreService = fitnessScoreService;
    }

    @Transactional
    public ProgressSummaryResponse getSummary() {
        User user = currentUserService.getCurrentUser();
        LocalDate weekStart = currentWeekStart();
        WeeklyScore currentScore = calculateAndSaveWeeklyScore(user, weekStart);
        int previousScore = weeklyScoreRepository
                .findFirstByUserAndWeekStartBeforeOrderByWeekStartDesc(user, weekStart)
                .map(WeeklyScore::getFitnessScore)
                .orElse(0);

        List<WorkoutLog> weekLogs = logsForWeek(user, weekStart);
        long plannedWorkouts = plannedWorkoutsForWeek(user, weekStart);

        return new ProgressSummaryResponse(
                currentScore.getFitnessScore(),
                previousScore,
                currentScore.getWorkoutScore(),
                currentScore.getConsistencyScore(),
                currentScore.getActivityScore(),
                currentScore.getRecoveryScore(),
                weekLogs.size(),
                plannedWorkouts,
                totalMinutes(weekLogs),
                currentStreak(weekLogs)
        );
    }

    @Transactional
    public List<WeeklyProgressResponse> getWeeklyProgress(int weeks) {
        User user = currentUserService.getCurrentUser();
        int safeWeeks = Math.max(1, Math.min(weeks, 52));
        LocalDate currentWeek = currentWeekStart();
        calculateAndSaveWeeklyScore(user, currentWeek);

        LocalDate from = currentWeek.minusWeeks(safeWeeks - 1L);
        return weeklyScoreRepository.findByUserAndWeekStartBetweenOrderByWeekStartAsc(user, from, currentWeek)
                .stream()
                .map(WeeklyProgressResponse::from)
                .toList();
    }

    WeeklyScore calculateAndSaveWeeklyScore(User user, LocalDate weekStart) {
        List<WorkoutLog> weekLogs = logsForWeek(user, weekStart);
        long plannedWorkouts = plannedWorkoutsForWeek(user, weekStart);
        FitnessScoreResult result = fitnessScoreService.calculate(plannedWorkouts, weekLogs);

        WeeklyScore score = weeklyScoreRepository.findByUserAndWeekStart(user, weekStart)
                .orElseGet(WeeklyScore::new);
        if (score.getUser() == null) {
            score.setUser(user);
            score.setWeekStart(weekStart);
        }
        score.setWorkoutScore(result.workoutScore());
        score.setConsistencyScore(result.consistencyScore());
        score.setActivityScore(result.activityScore());
        score.setRecoveryScore(result.recoveryScore());
        score.setFitnessScore(result.fitnessScore());
        return weeklyScoreRepository.save(score);
    }

    private List<WorkoutLog> logsForWeek(User user, LocalDate weekStart) {
        return workoutLogRepository.findByUserAndCompletedAtBetweenOrderByCompletedAtDesc(
                user,
                atStartOfDay(weekStart),
                atEndOfDay(weekStart.plusDays(6))
        );
    }

    private long plannedWorkoutsForWeek(User user, LocalDate weekStart) {
        return workoutPlanRepository
                .findFirstByUserAndStatusOrderByCreatedAtDesc(user, WorkoutPlanStatus.ACTIVE)
                .map(plan -> countPlannedSessions(plan, weekStart))
                .orElse(0L);
    }

    private long countPlannedSessions(WorkoutPlan plan, LocalDate weekStart) {
        return workoutSessionRepository.countByWorkoutPlanAndScheduledDateBetween(
                plan,
                weekStart,
                weekStart.plusDays(6)
        );
    }

    private int currentStreak(List<WorkoutLog> logs) {
        List<LocalDate> days = logs.stream()
                .map(log -> log.getCompletedAt().atZone(ZoneOffset.UTC).toLocalDate())
                .distinct()
                .sorted((left, right) -> right.compareTo(left))
                .toList();

        int streak = 0;
        LocalDate cursor = LocalDate.now(ZoneOffset.UTC);
        for (LocalDate day : days) {
            if (day.equals(cursor)) {
                streak++;
                cursor = cursor.minusDays(1);
            } else if (day.isBefore(cursor)) {
                break;
            }
        }
        return streak;
    }

    private int totalMinutes(List<WorkoutLog> logs) {
        return logs.stream().mapToInt(WorkoutLog::getDurationMinutes).sum();
    }

    private LocalDate currentWeekStart() {
        return LocalDate.now(ZoneOffset.UTC)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private Instant atStartOfDay(LocalDate date) {
        return date.atStartOfDay().toInstant(ZoneOffset.UTC);
    }

    private Instant atEndOfDay(LocalDate date) {
        return date.atTime(LocalTime.MAX).toInstant(ZoneOffset.UTC);
    }
}
