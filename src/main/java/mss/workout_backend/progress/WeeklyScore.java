package mss.workout_backend.progress;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import mss.workout_backend.user.User;

@Entity
@Table(name = "weekly_scores")
public class WeeklyScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "week_start", nullable = false)
    private LocalDate weekStart;

    @Column(name = "workout_score", nullable = false)
    private Integer workoutScore;

    @Column(name = "consistency_score", nullable = false)
    private Integer consistencyScore;

    @Column(name = "activity_score", nullable = false)
    private Integer activityScore;

    @Column(name = "recovery_score", nullable = false)
    private Integer recoveryScore;

    @Column(name = "fitness_score", nullable = false)
    private Integer fitnessScore;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDate getWeekStart() {
        return weekStart;
    }

    public void setWeekStart(LocalDate weekStart) {
        this.weekStart = weekStart;
    }

    public Integer getWorkoutScore() {
        return workoutScore;
    }

    public void setWorkoutScore(Integer workoutScore) {
        this.workoutScore = workoutScore;
    }

    public Integer getConsistencyScore() {
        return consistencyScore;
    }

    public void setConsistencyScore(Integer consistencyScore) {
        this.consistencyScore = consistencyScore;
    }

    public Integer getActivityScore() {
        return activityScore;
    }

    public void setActivityScore(Integer activityScore) {
        this.activityScore = activityScore;
    }

    public Integer getRecoveryScore() {
        return recoveryScore;
    }

    public void setRecoveryScore(Integer recoveryScore) {
        this.recoveryScore = recoveryScore;
    }

    public Integer getFitnessScore() {
        return fitnessScore;
    }

    public void setFitnessScore(Integer fitnessScore) {
        this.fitnessScore = fitnessScore;
    }
}
