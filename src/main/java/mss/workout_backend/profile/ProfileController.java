package mss.workout_backend.profile;

import jakarta.validation.Valid;
import mss.workout_backend.profile.dto.BodyOverviewResponse;
import mss.workout_backend.profile.dto.ProfileRequest;
import mss.workout_backend.profile.dto.ProfileResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ProfileResponse getProfile() {
        return profileService.getCurrentProfile();
    }

    @PutMapping
    public ProfileResponse upsertProfile(@Valid @RequestBody ProfileRequest request) {
        return profileService.upsertCurrentProfile(request);
    }

    @GetMapping("/body-overview")
    public BodyOverviewResponse getBodyOverview() {
        return profileService.getBodyOverview();
    }
}
