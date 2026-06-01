package com.magic.backend.auth.controller;

import com.magic.backend.auth.dto.*;
import com.magic.backend.auth.service.AuthenticationService;
import com.magic.backend.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(
            @Valid @RequestBody RegisterRequest request, HttpServletRequest servletRequest) {
        RegisterResponse response = authenticationService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully. Please verify your email.", response, servletRequest.getRequestURI()));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        LoginResponse response = authenticationService.login(request);
        return ResponseEntity
                .ok(ApiResponse.success("Login successful", response, servletRequest.getRequestURI()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<RefreshTokenResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request, HttpServletRequest servletRequest) {
        RefreshTokenResponse response = authenticationService.refresh(request);
        return ResponseEntity
                .ok(ApiResponse.success("Token refreshed successfully", response, servletRequest.getRequestURI()));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody RefreshTokenRequest request, HttpServletRequest servletRequest) {
        authenticationService.logout(request.getRefreshToken());
        return ResponseEntity
                .ok(ApiResponse.success("Logged out successfully", null, servletRequest.getRequestURI()));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request, HttpServletRequest servletRequest) {
        authenticationService.requestForgotPassword(request);
        return ResponseEntity
                .ok(ApiResponse.success("Password reset instructions generated.", null, servletRequest.getRequestURI()));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request, HttpServletRequest servletRequest) {
        authenticationService.executeResetPassword(request);
        return ResponseEntity
                .ok(ApiResponse.success("Password reset successfully.", null, servletRequest.getRequestURI()));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request, HttpServletRequest servletRequest) {
        authenticationService.verifyEmail(request);
        return ResponseEntity
                .ok(ApiResponse.success("Email verified successfully.", null, servletRequest.getRequestURI()));
    }
}
