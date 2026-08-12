package mss.workout_backend.common.exception;

import java.time.Instant;
import java.util.Map;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        Map<String, String> validationErrors
) {
    public static ApiErrorResponse of(int status, String error, String message) {
        return new ApiErrorResponse(Instant.now(), status, error, message, Map.of());
    }

    public static ApiErrorResponse validation(Map<String, String> validationErrors) {
        return new ApiErrorResponse(Instant.now(), 400, "Bad Request", "Validation failed", validationErrors);
    }
}
