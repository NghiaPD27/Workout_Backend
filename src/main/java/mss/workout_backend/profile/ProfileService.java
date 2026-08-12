package mss.workout_backend.profile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import mss.workout_backend.common.exception.ResourceNotFoundException;
import mss.workout_backend.profile.dto.BodyOverviewResponse;
import mss.workout_backend.profile.dto.ProfileRequest;
import mss.workout_backend.profile.dto.ProfileResponse;
import mss.workout_backend.security.CurrentUserService;
import mss.workout_backend.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
    private final ProfileRepository profileRepository;
    private final CurrentUserService currentUserService;

    public ProfileService(ProfileRepository profileRepository, CurrentUserService currentUserService) {
        this.profileRepository = profileRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getCurrentProfile() {
        return ProfileResponse.from(findCurrentProfile());
    }

    @Transactional
    public ProfileResponse upsertCurrentProfile(ProfileRequest request) {
        User user = currentUserService.getCurrentUser();
        Profile profile = profileRepository.findByUser(user).orElseGet(Profile::new);

        if (profile.getUser() == null) {
            profile.setUser(user);
        }

        profile.setBirthDate(request.birthDate());
        profile.setHeightCm(request.heightCm());
        profile.setWeightKg(request.weightKg());
        profile.setActivityLevel(request.activityLevel());
        profile.setExperienceLevel(request.experienceLevel());
        profile.setGoal(request.goal());
        profile.setDaysPerWeek(request.daysPerWeek());
        profile.setSessionMinutes(request.sessionMinutes());

        return ProfileResponse.from(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public BodyOverviewResponse getBodyOverview() {
        Profile profile = findCurrentProfile();
        return new BodyOverviewResponse(profile.getHeightCm(), profile.getWeightKg(), calculateBmi(profile));
    }

    private Profile findCurrentProfile() {
        User user = currentUserService.getCurrentUser();
        return profileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Profile was not found"));
    }

    private BigDecimal calculateBmi(Profile profile) {
        BigDecimal heightMeters = BigDecimal.valueOf(profile.getHeightCm())
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        return profile.getWeightKg()
                .divide(heightMeters.multiply(heightMeters), 2, RoundingMode.HALF_UP);
    }
}
