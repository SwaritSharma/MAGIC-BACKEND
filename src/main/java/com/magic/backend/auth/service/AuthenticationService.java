package com.magic.backend.auth.service;

import com.magic.backend.auth.dto.*;
import com.magic.backend.auth.entity.RefreshToken;
import com.magic.backend.auth.repository.RefreshTokenRepository;
import com.magic.backend.auth.security.JwtTokenProvider;
import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.exception.EmailAlreadyExistsException;
import com.magic.backend.common.exception.InvalidTokenException;
import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.common.exception.TokenExpiredException;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.entity.UserProfile;
import com.magic.backend.user.entity.UserPreference;
import com.magic.backend.user.mapper.UserMapper;
import com.magic.backend.user.repository.UserPreferenceRepository;
import com.magic.backend.user.repository.UserProfileRepository;
import com.magic.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserMapper userMapper;
    private final EmailVerificationService emailVerificationService;
    private final PasswordResetService passwordResetService;

    @Value("${app.refresh-expiration-ms:604800000}") // 7 days
    private long refreshExpirationMs;

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email is already registered: " + request.getEmail());
        }

        // 1. Create and save User
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();
        User savedUser = userRepository.save(user);

        // 2. Create and save UserProfile
        UserProfile profile = UserProfile.builder()
                .user(savedUser)
                .displayName(request.getDisplayName())
                .build();
        UserProfile savedProfile = userProfileRepository.save(profile);

        // 3. Create and save UserPreference
        UserPreference preference = UserPreference.builder()
                .user(savedUser)
                .build();
        userPreferenceRepository.save(preference);

        // 4. Generate email verification token initially
        emailVerificationService.generateVerificationToken(savedUser);

        log.info("Successfully registered user: {}", savedUser.getEmail());
        return userMapper.toRegisterResponse(savedUser, savedProfile);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        UserProfile profile = userProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found"));

        // Generate tokens
        String accessToken = tokenProvider.generateAccessToken(authentication);
        RefreshToken refreshToken = createRefreshToken(user);

        log.info("Successfully logged in user: {}", user.getEmail());
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .userId(user.getId())
                .email(user.getEmail())
                .displayName(profile.getDisplayName())
                .build();
    }

    @Transactional
    public RefreshTokenResponse refresh(RefreshTokenRequest request) {
        RefreshToken oldToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));

        if (oldToken.getRevoked()) {
            // Potential attack: reuse of revoked token! Revoke all tokens for this user as a safeguard.
            refreshTokenRepository.deleteByUser(oldToken.getUser());
            throw new InvalidTokenException("Refresh token was previously revoked. All sessions invalidated.");
        }

        if (oldToken.getExpiryDate().isBefore(OffsetDateTime.now())) {
            refreshTokenRepository.delete(oldToken);
            throw new TokenExpiredException("Refresh token has expired. Please login again.");
        }

        // Implement Refresh Token Rotation (RTR):
        // 1. Revoke the old token
        oldToken.setRevoked(true);
        refreshTokenRepository.save(oldToken);

        // 2. Generate new tokens
        User user = oldToken.getUser();
        String newAccessToken = tokenProvider.generateAccessToken(user.getId(), user.getEmail());
        RefreshToken newRefreshToken = createRefreshToken(user);

        log.info("Rotated refresh token successfully for user: {}", user.getEmail());
        return RefreshTokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken.getToken())
                .build();
    }

    @Transactional
    public void logout(String refreshTokenString) {
        RefreshToken token = refreshTokenRepository.findByToken(refreshTokenString)
                .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));
        refreshTokenRepository.delete(token);
        log.info("Successfully logged out user: {}", token.getUser().getEmail());
    }

    @Transactional
    public void requestForgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getEmail()));

        // Generate reset token (will log/store it)
        passwordResetService.generateResetToken(user);
        // Note: Real production system would trigger email sending async here
    }

    @Transactional
    public void executeResetPassword(ResetPasswordRequest request) {
        User user = passwordResetService.validateAndUseResetToken(request.getToken());
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        log.info("Password reset successfully for user: {}", user.getEmail());
    }

    @Transactional
    public void verifyEmail(VerifyEmailRequest request) {
        emailVerificationService.validateVerificationToken(request.getToken());
    }

    private RefreshToken createRefreshToken(User user) {
        String tokenString = UUID.randomUUID().toString();
        OffsetDateTime expiryDate = OffsetDateTime.now().plusSeconds(refreshExpirationMs / 1000);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(tokenString)
                .expiryDate(expiryDate)
                .revoked(false)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }
}
