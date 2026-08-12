package mss.workout_backend.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import mss.workout_backend.auth.dto.LoginRequest;
import mss.workout_backend.auth.dto.RegisterRequest;
import mss.workout_backend.common.exception.BadRequestException;
import mss.workout_backend.profile.ProfileRepository;
import mss.workout_backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AuthServiceTests {
    @Autowired
    private AuthService authService;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        profileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registerCreatesUserAndReturnsTokens() {
        var response = authService.register(new RegisterRequest("Nghia", "Example@Gmail.com", "password123"));

        assertNotNull(response.accessToken());
        assertNotNull(response.refreshToken());
        assertEquals("example@gmail.com", response.user().email());
        assertEquals("Nghia", response.user().name());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        authService.register(new RegisterRequest("Nghia", "example@gmail.com", "password123"));

        assertThrows(
                BadRequestException.class,
                () -> authService.register(new RegisterRequest("Other", "EXAMPLE@gmail.com", "password123"))
        );
    }

    @Test
    void loginReturnsTokensForValidCredentials() {
        authService.register(new RegisterRequest("Nghia", "example@gmail.com", "password123"));

        var response = authService.login(new LoginRequest("example@gmail.com", "password123"));

        assertNotNull(response.accessToken());
        assertNotNull(response.refreshToken());
        assertEquals("example@gmail.com", response.user().email());
    }
}
