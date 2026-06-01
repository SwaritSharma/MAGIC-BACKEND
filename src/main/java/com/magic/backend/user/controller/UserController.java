package com.magic.backend.user.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.user.dto.PreferenceResponse;
import com.magic.backend.user.dto.UpdatePreferenceRequest;
import com.magic.backend.user.dto.UpdateProfileRequest;
import com.magic.backend.user.dto.UserProfileResponse;
import com.magic.backend.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal principal, HttpServletRequest servletRequest) {
        UserProfileResponse response = userService.getProfile(principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateMyProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest request, HttpServletRequest servletRequest) {
        UserProfileResponse response = userService.updateProfile(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/me/preferences")
    public ResponseEntity<ApiResponse<PreferenceResponse>> getMyPreferences(
            @AuthenticationPrincipal UserPrincipal principal, HttpServletRequest servletRequest) {
        PreferenceResponse response = userService.getPreferences(principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Preferences retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @PutMapping("/me/preferences")
    public ResponseEntity<ApiResponse<PreferenceResponse>> updateMyPreferences(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdatePreferenceRequest request, HttpServletRequest servletRequest) {
        PreferenceResponse response = userService.updatePreferences(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Preferences updated successfully", response, servletRequest.getRequestURI()));
    }
}
