package mss.workout_backend.profile;

import java.util.Optional;
import mss.workout_backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByUser(User user);
}
