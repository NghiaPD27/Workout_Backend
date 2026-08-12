package mss.workout_backend.auth.dto;

import mss.workout_backend.user.User;

public record AuthUserResponse(
        Long id,
        String name,
        String email
) {
    public static AuthUserResponse from(User user) {
        return new AuthUserResponse(user.getId(), user.getName(), user.getEmail());
    }
}
