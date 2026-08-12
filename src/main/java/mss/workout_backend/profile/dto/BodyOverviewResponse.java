package mss.workout_backend.profile.dto;

import java.math.BigDecimal;

public record BodyOverviewResponse(
        Integer heightCm,
        BigDecimal weightKg,
        BigDecimal bmi
) {
}
