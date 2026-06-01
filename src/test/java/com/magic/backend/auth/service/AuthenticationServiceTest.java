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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserProfileRepository userProfileRepository;
    @Mock
    private UserPreferenceRepository userPreferenceRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtTokenProvider tokenProvider;
    @Mock
    private UserMapper userMapper;
    @Mock
    private EmailVerificationService emailVerificationService;
    @Mock
    private PasswordResetService passwordResetService;

    @InjectMocks
    private AuthenticationService authenticationService;

    private User user;
    private UserProfile profile;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        user = User.builder().email("test@example.com").passwordHash("encodedPassword").build();
        user.setId(userId);

        profile = UserProfile.builder().user(user).displayName("Test User").build();
        profile.setId(UUID.randomUUID());
    }

    @Test
    void register_Success() {
        RegisterRequest request = RegisterRequest.builder()
                .email("test@example.com")
                .password("password123")
                .displayName("Test User")
                .build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(profile);
        when(userPreferenceRepository.save(any(UserPreference.class))).thenReturn(new UserPreference());
        when(userMapper.toRegisterResponse(any(User.class), any(UserProfile.class)))
                .thenReturn(RegisterResponse.builder().userId(userId).email("test@example.com").displayName("Test User").build());

        RegisterResponse response = authenticationService.register(request);

        assertNotNull(response);
        assertEquals("test@example.com", response.getEmail());
        assertEquals("Test User", response.getDisplayName());
        verify(emailVerificationService, times(1)).generateVerificationToken(any(User.class));
    }

    @Test
    void register_EmailAlreadyExists_ThrowsException() {
        RegisterRequest request = RegisterRequest.builder()
                .email("test@example.com")
                .password("password123")
                .displayName("Test User")
                .build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> authenticationService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_Success() {
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com")
                .password("password123")
                .build();

        Authentication authentication = mock(Authentication.class);
        UserPrincipal principal = new UserPrincipal(userId, "test@example.com", "encodedPassword", Collections.emptyList(), true, Collections.emptyMap());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(principal);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(tokenProvider.generateAccessToken(authentication)).thenReturn("jwtAccessToken");
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LoginResponse response = authenticationService.login(request);

        assertNotNull(response);
        assertEquals("jwtAccessToken", response.getAccessToken());
        assertEquals("test@example.com", response.getEmail());
        assertNotNull(response.getRefreshToken());
    }

    @Test
    void refresh_Success_RTR() {
        RefreshTokenRequest request = RefreshTokenRequest.builder().refreshToken("oldRefreshToken").build();
        RefreshToken oldToken = RefreshToken.builder()
                .user(user)
                .token("oldRefreshToken")
                .expiryDate(OffsetDateTime.now().plusHours(1))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByToken("oldRefreshToken")).thenReturn(Optional.of(oldToken));
        when(tokenProvider.generateAccessToken(userId, "test@example.com")).thenReturn("newAccessToken");
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RefreshTokenResponse response = authenticationService.refresh(request);

        assertNotNull(response);
        assertEquals("newAccessToken", response.getAccessToken());
        assertNotEquals("oldRefreshToken", response.getRefreshToken());
        assertTrue(oldToken.getRevoked()); // Verify old token is revoked
    }

    @Test
    void refresh_ExpiredToken_ThrowsException() {
        RefreshTokenRequest request = RefreshTokenRequest.builder().refreshToken("expiredToken").build();
        RefreshToken expiredToken = RefreshToken.builder()
                .user(user)
                .token("expiredToken")
                .expiryDate(OffsetDateTime.now().minusHours(1))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByToken("expiredToken")).thenReturn(Optional.of(expiredToken));

        assertThrows(TokenExpiredException.class, () -> authenticationService.refresh(request));
    }

    @Test
    void refresh_RevokedTokenReuse_InvalidatesAllSessions() {
        RefreshTokenRequest request = RefreshTokenRequest.builder().refreshToken("revokedToken").build();
        RefreshToken revokedToken = RefreshToken.builder()
                .user(user)
                .token("revokedToken")
                .expiryDate(OffsetDateTime.now().plusHours(1))
                .revoked(true)
                .build();

        when(refreshTokenRepository.findByToken("revokedToken")).thenReturn(Optional.of(revokedToken));

        assertThrows(InvalidTokenException.class, () -> authenticationService.refresh(request));
        verify(refreshTokenRepository, times(1)).deleteByUser(user); // All sessions deleted!
    }

    @Test
    void logout_Success() {
        RefreshToken token = RefreshToken.builder().user(user).token("activeToken").build();
        when(refreshTokenRepository.findByToken("activeToken")).thenReturn(Optional.of(token));

        authenticationService.logout("activeToken");

        verify(refreshTokenRepository, times(1)).delete(token);
    }
}
