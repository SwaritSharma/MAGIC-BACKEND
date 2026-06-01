package com.magic.backend.user.service;

import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.user.dto.PreferenceResponse;
import com.magic.backend.user.dto.UpdatePreferenceRequest;
import com.magic.backend.user.dto.UpdateProfileRequest;
import com.magic.backend.user.dto.UserProfileResponse;
import com.magic.backend.user.entity.UserPreference;
import com.magic.backend.user.entity.UserProfile;
import com.magic.backend.user.mapper.UserPreferenceMapper;
import com.magic.backend.user.mapper.UserProfileMapper;
import com.magic.backend.user.repository.UserPreferenceRepository;
import com.magic.backend.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserProfileRepository userProfileRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final UserProfileMapper userProfileMapper;
    private final UserPreferenceMapper userPreferenceMapper;

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(UUID userId) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found for user: " + userId));
        return userProfileMapper.toResponse(profile);
    }

    @Transactional
    public UserProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found for user: " + userId));

        userProfileMapper.updateEntityFromDto(request, profile);
        UserProfile savedProfile = userProfileRepository.save(profile);
        log.info("Profile updated successfully for user: {}", userId);
        return userProfileMapper.toResponse(savedProfile);
    }

    @Transactional(readOnly = true)
    public PreferenceResponse getPreferences(UUID userId) {
        UserPreference preference = userPreferenceRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Preferences not found for user: " + userId));
        return userPreferenceMapper.toResponse(preference);
    }

    @Transactional
    public PreferenceResponse updatePreferences(UUID userId, UpdatePreferenceRequest request) {
        UserPreference preference = userPreferenceRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Preferences not found for user: " + userId));

        userPreferenceMapper.updateEntityFromDto(request, preference);
        UserPreference savedPreference = userPreferenceRepository.save(preference);
        log.info("Preferences updated successfully for user: {}", userId);
        return userPreferenceMapper.toResponse(savedPreference);
    }
}
