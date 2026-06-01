package com.magic.backend.auth.controller;

import com.magic.backend.auth.dto.LoginRequest;
import com.magic.backend.auth.dto.LoginResponse;
import com.magic.backend.auth.dto.RegisterRequest;
import com.magic.backend.auth.dto.RegisterResponse;
import com.magic.backend.auth.service.AuthenticationService;
import com.magic.backend.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private HttpServletRequest servletRequest;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        when(servletRequest.getRequestURI()).thenReturn("/api/v1/auth/mock");
    }

    @Test
    void register_Success() {
        RegisterRequest request = RegisterRequest.builder()
                .email("test@example.com")
                .password("password123")
                .displayName("Test User")
                .build();

        RegisterResponse responseDto = RegisterResponse.builder()
                .userId(UUID.randomUUID())
                .email("test@example.com")
                .displayName("Test User")
                .build();

        when(authenticationService.register(any(RegisterRequest.class))).thenReturn(responseDto);

        ResponseEntity<ApiResponse<RegisterResponse>> response = authController.register(request, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(true, response.getBody().isSuccess());
        assertEquals("test@example.com", response.getBody().getData().getEmail());
        assertEquals("Test User", response.getBody().getData().getDisplayName());
    }

    @Test
    void login_Success() {
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com")
                .password("password123")
                .build();

        LoginResponse responseDto = LoginResponse.builder()
                .accessToken("jwtAccessToken")
                .refreshToken("refreshTokenUUID")
                .userId(UUID.randomUUID())
                .email("test@example.com")
                .displayName("Test User")
                .build();

        when(authenticationService.login(any(LoginRequest.class))).thenReturn(responseDto);

        ResponseEntity<ApiResponse<LoginResponse>> response = authController.login(request, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(true, response.getBody().isSuccess());
        assertEquals("jwtAccessToken", response.getBody().getData().getAccessToken());
        assertEquals("refreshTokenUUID", response.getBody().getData().getRefreshToken());
    }
}
