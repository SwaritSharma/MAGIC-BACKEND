package com.magic.backend.tuffy.voice.service;

import com.magic.backend.common.exception.BusinessException;
import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.repository.RelationshipRepository;
import com.magic.backend.relationship.service.RelationshipService;
import com.magic.backend.tuffy.engine.ContextBuilderService;
import com.magic.backend.tuffy.engine.SystemPromptBuilder;
import com.magic.backend.tuffy.provider.AiProvider;
import com.magic.backend.tuffy.provider.SpeechToTextProvider;
import com.magic.backend.tuffy.provider.TextToSpeechProvider;
import com.magic.backend.tuffy.voice.dto.VoiceChatRequest;
import com.magic.backend.tuffy.voice.dto.VoiceChatResponse;
import com.magic.backend.tuffy.voice.entity.*;
import com.magic.backend.tuffy.voice.repository.VoiceInteractionRepository;
import com.magic.backend.tuffy.voice.repository.VoiceMessageRepository;
import com.magic.backend.tuffy.voice.repository.VoicePreferenceRepository;
import com.magic.backend.tuffy.voice.repository.VoiceSessionRepository;
import com.magic.backend.tuffy.voice.storage.AudioStorageProvider;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.entity.UserPreference;
import com.magic.backend.user.repository.UserPreferenceRepository;
import com.magic.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TuffyVoiceService {

    private final RelationshipService relationshipService;
    private final RelationshipRepository relationshipRepository;
    private final UserRepository userRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final VoicePreferenceRepository voicePreferenceRepository;

    private final SpeechToTextProvider sttProvider;
    private final ContextBuilderService contextBuilderService;
    private final SystemPromptBuilder promptBuilder;
    private final AiProvider aiProvider;
    private final TextToSpeechProvider ttsProvider;
    private final AudioStorageProvider audioStorageProvider;
    private final VoiceMoodDetector moodDetector;

    private final VoiceSessionRepository sessionRepository;
    private final VoiceMessageRepository messageRepository;
    private final VoiceInteractionRepository interactionRepository;

    @Value("${tuffy.voice.session.timeout.minutes:10}")
    private int sessionTimeoutMinutes;

    @Transactional
    public VoiceChatResponse processVoiceChat(UUID currentUserId, VoiceChatRequest request) {
        log.info("Processing voice chat for user {} in relationship {}", currentUserId, request.getRelationshipId());
        
        // 1. Security & Validation
        relationshipService.validateMembership(currentUserId, request.getRelationshipId());
        
        // Ensure audio is present and within format restrictions
        MultipartFile audioFile = request.getAudioData();
        if (audioFile == null || audioFile.isEmpty()) {
            throw new BusinessException("Audio data is required");
        }
        
        String contentType = audioFile.getContentType();
        if (contentType == null || !(contentType.equals("audio/webm") || contentType.equals("audio/wav") || contentType.equals("audio/mp3"))) {
            throw new BusinessException("Unsupported audio format. Allowed formats: audio/webm, audio/wav, audio/mp3");
        }

        try {
            byte[] audioBytes = audioFile.getBytes();

            // 2. Speech to Text
            String transcript = sttProvider.transcribeAudio(audioBytes, request.getLanguage(), request.getFormat());
            VoiceMood detectedMood = moodDetector.detectMoodFromTranscript(transcript);

            // 3. Build Context & AI Prompt
            UserPreference userPref = userPreferenceRepository.findByUserId(currentUserId).orElse(null);
            Relationship relationship = relationshipRepository.findById(request.getRelationshipId())
                    .orElseThrow(() -> new ResourceNotFoundException("Relationship not found"));
            
            String context = contextBuilderService.buildContextPackage(request.getRelationshipId(), currentUserId, transcript);
            String systemPrompt = promptBuilder.buildPrompt(userPref, relationship, detectedMood.name());

            // 4. Generate AI Response
            String tuffyResponse = aiProvider.generateResponse(systemPrompt, context, transcript);
            VoiceMood responseMood = moodDetector.detectMoodFromTranscript(tuffyResponse);

            // 5. Text to Speech
            VoicePreference voicePref = voicePreferenceRepository.findByUserId(currentUserId)
                    .orElse(VoicePreference.builder().build()); // fallback to defaults
            
            byte[] responseAudioBytes = ttsProvider.generateAudio(
                    tuffyResponse, 
                    voicePref.getVoiceName(), 
                    voicePref.getSpeechSpeed(), 
                    voicePref.getSpeechPitch()
            );

            // 6. Store Audio
            String tuffyAudioUrl = audioStorageProvider.storeAudio(responseAudioBytes, "tuffy_response.webm");
            String userAudioUrl = audioStorageProvider.storeAudio(audioBytes, "user_input_" + request.getFormat());

            // 7. Session & Persistence
            User currentUser = userRepository.findById(currentUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            VoiceSession session = getOrCreateSession(currentUser, relationship);
            
            VoiceMessage userMsg = VoiceMessage.builder()
                    .session(session)
                    .speaker("USER")
                    .transcript(transcript)
                    .audioUrl(userAudioUrl)
                    .build();
            userMsg = messageRepository.save(userMsg);
            
            VoiceMessage tuffyMsg = VoiceMessage.builder()
                    .session(session)
                    .speaker("TUFFY")
                    .transcript(tuffyResponse)
                    .audioUrl(tuffyAudioUrl)
                    .build();
            tuffyMsg = messageRepository.save(tuffyMsg);
            
            VoiceInteraction interaction = VoiceInteraction.builder()
                    .session(session)
                    .userMessage(userMsg)
                    .tuffyMessage(tuffyMsg)
                    .detectedMood(detectedMood)
                    .responseMood(responseMood)
                    .build();
            interaction = interactionRepository.save(interaction);
            
            session.setMessageCount(session.getMessageCount() + 2);
            session.setUpdatedAt(LocalDateTime.now());
            sessionRepository.save(session);
            
            return VoiceChatResponse.builder()
                    .transcript(transcript)
                    .tuffyResponse(tuffyResponse)
                    .audioUrl(tuffyAudioUrl)
                    .detectedMood(detectedMood)
                    .responseMood(responseMood)
                    .sessionId(session.getId())
                    .interactionId(interaction.getId())
                    .build();

        } catch (IOException e) {
            log.error("Failed to process audio upload", e);
            throw new BusinessException("Failed to process audio upload: " + e.getMessage());
        }
    }
    
    private VoiceSession getOrCreateSession(User user, Relationship relationship) {
        return sessionRepository.findByUserIdAndRelationshipIdAndSessionStatus(
                user.getId(), relationship.getId(), VoiceSessionStatus.ACTIVE)
                .map(session -> {
                    // Check timeout
                    if (session.getUpdatedAt() != null && session.getUpdatedAt().plusMinutes(sessionTimeoutMinutes).isBefore(LocalDateTime.now())) {
                        session.setSessionStatus(VoiceSessionStatus.TIMED_OUT);
                        session.setEndedAt(LocalDateTime.now());
                        sessionRepository.save(session);
                        return createNewSession(user, relationship);
                    }
                    return session;
                })
                .orElseGet(() -> createNewSession(user, relationship));
    }
    
    private VoiceSession createNewSession(User user, Relationship relationship) {
        return sessionRepository.save(VoiceSession.builder()
                .user(user)
                .relationship(relationship)
                .build());
    }
}
