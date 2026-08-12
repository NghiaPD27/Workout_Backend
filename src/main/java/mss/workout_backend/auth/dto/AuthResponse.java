package mss.workout_backend.auth.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        AuthUserResponse user
) {
}
