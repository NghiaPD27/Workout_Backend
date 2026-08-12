package mss.workout_backend.auth;

import io.jsonwebtoken.JwtException;
import mss.workout_backend.auth.dto.AuthResponse;
import mss.workout_backend.auth.dto.AuthUserResponse;
import mss.workout_backend.auth.dto.LoginRequest;
import mss.workout_backend.auth.dto.RefreshTokenRequest;
import mss.workout_backend.auth.dto.RegisterRequest;
import mss.workout_backend.common.exception.BadRequestException;
import mss.workout_backend.common.exception.UnauthorizedException;
import mss.workout_backend.security.JwtService;
import mss.workout_backend.user.User;
import mss.workout_backend.user.UserRepository;
import mss.workout_backend.user.UserRole;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("Email is already registered");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.USER);
        User savedUser = userRepository.save(user);

        return buildAuthResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshTokenRequest request) {
        try {
            if (!jwtService.isRefreshToken(request.refreshToken())) {
                throw new UnauthorizedException("Invalid refresh token");
            }

            String email = jwtService.extractSubject(request.refreshToken());
            User user = userRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new UnauthorizedException("Refresh token user was not found"));

            return buildAuthResponse(user);
        } catch (JwtException | IllegalArgumentException exception) {
            throw new UnauthorizedException("Invalid refresh token");
        }
    }

    private AuthResponse buildAuthResponse(User user) {
        return new AuthResponse(
                jwtService.generateAccessToken(user.getId(), user.getEmail()),
                jwtService.generateRefreshToken(user.getId(), user.getEmail()),
                AuthUserResponse.from(user)
        );
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
