package mss.workout_backend.profile;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import mss.workout_backend.auth.AuthService;
import mss.workout_backend.auth.dto.RegisterRequest;
import mss.workout_backend.profile.dto.ProfileRequest;
import mss.workout_backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@SpringBootTest
class ProfileServiceTests {
    @Autowired
    private AuthService authService;

    @Autowired
    private ProfileService profileService;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        SecurityContextHolder.clearContext();
        profileRepository.deleteAll();
        userRepository.deleteAll();
        authService.register(new RegisterRequest("Nghia", "example@gmail.com", "password123"));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("example@gmail.com", null)
        );
    }

    @Test
    void upsertCurrentProfileCreatesProfile() {
        var response = profileService.upsertCurrentProfile(profileRequest());

        assertEquals(170, response.heightCm());
        assertEquals(0, BigDecimal.valueOf(65).compareTo(response.weightKg()));
        assertEquals(ActivityLevel.LOW, response.activityLevel());
        assertEquals(ExperienceLevel.BEGINNER, response.experienceLevel());
        assertEquals(FitnessGoal.IMPROVE_FITNESS, response.goal());
    }

    @Test
    void bodyOverviewCalculatesBmi() {
        profileService.upsertCurrentProfile(profileRequest());

        var response = profileService.getBodyOverview();

        assertEquals(170, response.heightCm());
        assertEquals(new BigDecimal("22.49"), response.bmi());
    }

    private ProfileRequest profileRequest() {
        return new ProfileRequest(
                LocalDate.of(2000, 1, 1),
                170,
                BigDecimal.valueOf(65),
                ActivityLevel.LOW,
                ExperienceLevel.BEGINNER,
                FitnessGoal.IMPROVE_FITNESS,
                3,
                30
        );
    }
}
