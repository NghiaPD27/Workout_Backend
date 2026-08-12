package mss.workout_backend.workout;

import java.util.ArrayList;
import java.util.List;
import mss.workout_backend.profile.ExperienceLevel;
import mss.workout_backend.profile.FitnessGoal;
import mss.workout_backend.profile.Profile;
import org.springframework.stereotype.Service;

@Service
public class WorkoutPlanGeneratorService {
    public List<WorkoutType> determineWeeklySplit(Profile profile) {
        int daysPerWeek = profile.getDaysPerWeek();
        FitnessGoal goal = profile.getGoal();

        if (daysPerWeek <= 1) {
            return List.of(WorkoutType.FULL_BODY);
        }
        if (daysPerWeek == 2) {
            return List.of(WorkoutType.FULL_BODY, WorkoutType.FULL_BODY);
        }
        if (daysPerWeek == 3) {
            return threeDaySplit(goal);
        }
        if (daysPerWeek == 4) {
            return fourDaySplit(goal);
        }
        if (daysPerWeek == 5) {
            return List.of(
                    WorkoutType.UPPER,
                    WorkoutType.LOWER,
                    WorkoutType.CARDIO,
                    WorkoutType.FULL_BODY,
                    WorkoutType.MOBILITY
            );
        }
        if (daysPerWeek == 6) {
            return List.of(
                    WorkoutType.UPPER,
                    WorkoutType.LOWER,
                    WorkoutType.CORE,
                    WorkoutType.CARDIO,
                    WorkoutType.FULL_BODY,
                    WorkoutType.MOBILITY
            );
        }
        return List.of(
                WorkoutType.UPPER,
                WorkoutType.LOWER,
                WorkoutType.CORE,
                WorkoutType.CARDIO,
                WorkoutType.FULL_BODY,
                WorkoutType.MOBILITY,
                WorkoutType.CARDIO
        );
    }

    public List<Integer> determineDayOffsets(int daysPerWeek) {
        return switch (daysPerWeek) {
            case 1 -> List.of(0);
            case 2 -> List.of(0, 3);
            case 3 -> List.of(0, 2, 5);
            case 4 -> List.of(0, 1, 3, 5);
            case 5 -> List.of(0, 1, 2, 4, 5);
            case 6 -> List.of(0, 1, 2, 3, 4, 5);
            default -> List.of(0, 1, 2, 3, 4, 5, 6);
        };
    }

    public int targetExerciseCount(Profile profile, WorkoutType workoutType) {
        int sessionMinutes = profile.getSessionMinutes();
        int base = sessionMinutes <= 25 ? 4 : sessionMinutes <= 45 ? 5 : 6;
        if (workoutType == WorkoutType.CARDIO || workoutType == WorkoutType.MOBILITY) {
            return Math.max(3, base - 1);
        }
        if (profile.getExperienceLevel() == ExperienceLevel.BEGINNER) {
            return base;
        }
        return Math.min(7, base + 1);
    }

    private List<WorkoutType> threeDaySplit(FitnessGoal goal) {
        if (goal == FitnessGoal.LOSE_WEIGHT || goal == FitnessGoal.STAY_ACTIVE) {
            return List.of(WorkoutType.FULL_BODY, WorkoutType.CARDIO, WorkoutType.FULL_BODY);
        }
        if (goal == FitnessGoal.BUILD_MUSCLE) {
            return List.of(WorkoutType.UPPER, WorkoutType.LOWER, WorkoutType.FULL_BODY);
        }
        return List.of(WorkoutType.FULL_BODY, WorkoutType.CARDIO, WorkoutType.FULL_BODY);
    }

    private List<WorkoutType> fourDaySplit(FitnessGoal goal) {
        List<WorkoutType> split = new ArrayList<>();
        split.add(WorkoutType.UPPER);
        split.add(WorkoutType.LOWER);
        split.add(goal == FitnessGoal.BUILD_MUSCLE ? WorkoutType.CORE : WorkoutType.CARDIO);
        split.add(WorkoutType.FULL_BODY);
        return split;
    }
}
