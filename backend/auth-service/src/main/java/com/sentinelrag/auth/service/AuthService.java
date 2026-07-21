package com.sentinelrag.auth.service;

import com.sentinelrag.auth.dto.*;
import com.sentinelrag.auth.entity.Role;
import com.sentinelrag.auth.entity.Team;
import com.sentinelrag.auth.entity.User;
import com.sentinelrag.auth.exception.AuthException;
import com.sentinelrag.auth.repository.TeamRepository;
import com.sentinelrag.auth.repository.UserRepository;
import com.sentinelrag.auth.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, TeamRepository teamRepository,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new AuthException("Email already registered");
        }

        // Find or create team
        Team team;
        if (request.teamId() != null) {
            team = teamRepository.findById(request.teamId())
                    .orElseThrow(() -> new AuthException("Team not found"));
        } else if (request.teamName() != null && !request.teamName().isBlank()) {
            team = teamRepository.findByName(request.teamName())
                    .orElseGet(() -> {
                        Team newTeam = new Team();
                        newTeam.setName(request.teamName());
                        return teamRepository.save(newTeam);
                    });
        } else {
            // Default team
            team = teamRepository.findById(UUID.fromString("a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11"))
                    .orElseThrow(() -> new AuthException("Default team not found"));
        }

        // Determine role
        Role role = Role.RESPONDER;
        if (request.role() != null && !request.role().isBlank()) {
            try {
                role = Role.valueOf(request.role().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new AuthException("Invalid role: " + request.role());
            }
        }

        // Create user
        User user = new User();
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setRole(role);
        user.setTeam(team);

        // Generate tokens
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail(), role.name(), team.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());
        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiry(Instant.now().plus(jwtUtil.getRefreshExpiryMs(), ChronoUnit.MILLIS));

        user = userRepository.save(user);

        // Regenerate tokens with actual persisted ID
        accessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail(), role.name(), team.getId());
        refreshToken = jwtUtil.generateRefreshToken(user.getId());
        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiry(Instant.now().plus(jwtUtil.getRefreshExpiryMs(), ChronoUnit.MILLIS));
        userRepository.save(user);

        return new AuthResponse(
                accessToken, refreshToken, user.getId(),
                user.getEmail(), user.getFullName(),
                role.name(), team.getId(), team.getName()
        );
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new AuthException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new AuthException("Invalid email or password");
        }

        Team team = user.getTeam();
        String accessToken = jwtUtil.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name(), team.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiry(Instant.now().plus(jwtUtil.getRefreshExpiryMs(), ChronoUnit.MILLIS));
        userRepository.save(user);

        return new AuthResponse(
                accessToken, refreshToken, user.getId(),
                user.getEmail(), user.getFullName(),
                user.getRole().name(), team.getId(), team.getName()
        );
    }

    public AuthResponse refresh(RefreshRequest request) {
        User user = userRepository.findByRefreshToken(request.refreshToken())
                .orElseThrow(() -> new AuthException("Invalid refresh token"));

        if (user.getRefreshTokenExpiry() == null || user.getRefreshTokenExpiry().isBefore(Instant.now())) {
            throw new AuthException("Refresh token expired");
        }

        Team team = user.getTeam();
        String accessToken = jwtUtil.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name(), team.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        // Rotate refresh token
        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiry(Instant.now().plus(jwtUtil.getRefreshExpiryMs(), ChronoUnit.MILLIS));
        userRepository.save(user);

        return new AuthResponse(
                accessToken, refreshToken, user.getId(),
                user.getEmail(), user.getFullName(),
                user.getRole().name(), team.getId(), team.getName()
        );
    }
}
