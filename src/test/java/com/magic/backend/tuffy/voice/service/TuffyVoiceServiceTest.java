package com.magic.backend.tuffy.voice.service;

import com.magic.backend.common.exception.BusinessException;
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
import com.magic.backend.tuffy.voice.entity.VoiceMood;
import com.magic.backend.tuffy.voice.entity.VoiceSession;
import com.magic.backend.tuffy.voice.repository.VoiceInteractionRepository;
import com.magic.backend.tuffy.voice.repository.VoiceMessageRepository;
import com.magic.backend.tuffy.voice.repository.VoicePreferenceRepository;
import com.magic.backend.tuffy.voice.repository.VoiceSessionRepository;
import com.magic.backend.tuffy.voice.storage.AudioStorageProvider;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.repository.UserPreferenceRepository;
import com.magic.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TuffyVoiceServiceTest {

    @Mock private RelationshipService relationshipService;
    @Mock private RelationshipRepository relationshipRepository;
    @Mock private UserRepository userRepository;
    @Mock private UserPreferenceRepository userPreferenceRepository;
    @Mock private VoicePreferenceRepository voicePreferenceRepository;
    @Mock private SpeechToTextProvider sttProvider;
    @Mock private ContextBuilderService contextBuilderService;
    @Mock private SystemPromptBuilder promptBuilder;
    @Mock private AiProvider aiProvider;
    @Mock private TextToSpeechProvider ttsProvider;
    @Mock private AudioStorageProvider audioStorageProvider;
    @Mock private VoiceMoodDetector moodDetector;
    @Mock private VoiceSessionRepository sessionRepository;
    @Mock private VoiceMessageRepository messageRepository;
    @Mock private VoiceInteractionRepository interactionRepository;

    @InjectMocks
    private TuffyVoiceService voiceService;

    private UUID userId;
    private UUID relationshipId;
    private User mockUser;
    private Relationship mockRelationship;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        relationshipId = UUID.randomUUID();
        mockUser = new User();
        mockUser.setId(userId);
        mockRelationship = new Relationship();
        mockRelationship.setId(relationshipId);
        ReflectionTestUtils.setField(voiceService, "sessionTimeoutMinutes", 10);
    }

    @Test
    @DisplayName("Should successfully process voice chat")
    void testProcessVoiceChat() {
        // Arrange
        MockMultipartFile audioFile = new MockMultipartFile("audioData", "test.webm", "audio/webm", new byte[]{1,2,3});
        VoiceChatRequest request = new VoiceChatRequest();
        request.setRelationshipId(relationshipId);
        request.setAudioData(audioFile);

        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(sttProvider.transcribeAudio(any(), anyString(), anyString())).thenReturn("Hello Tuffy");
        when(moodDetector.detectMoodFromTranscript("Hello Tuffy")).thenReturn(VoiceMood.HAPPY);
        
        when(userPreferenceRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(relationshipRepository.findById(relationshipId)).thenReturn(Optional.of(mockRelationship));
        
        when(contextBuilderService.buildContextPackage(relationshipId, userId, "Hello Tuffy")).thenReturn("Mock Context");
        when(promptBuilder.buildPrompt(null, mockRelationship, "HAPPY")).thenReturn("Mock Prompt");
        
        when(aiProvider.generateResponse("Mock Prompt", "Mock Context", "Hello Tuffy")).thenReturn("Hello User");
        when(moodDetector.detectMoodFromTranscript("Hello User")).thenReturn(VoiceMood.HAPPY);
        
        when(voicePreferenceRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(ttsProvider.generateAudio(eq("Hello User"), any(), anyDouble(), anyDouble())).thenReturn(new byte[]{4,5,6});
        
        when(audioStorageProvider.storeAudio(any(), anyString())).thenReturn("mockUrl");
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(sessionRepository.findByUserIdAndRelationshipIdAndSessionStatus(any(), any(), any()))
                .thenReturn(Optional.empty());
        
        VoiceSession newSession = VoiceSession.builder().user(mockUser).relationship(mockRelationship).build();
        newSession.setId(UUID.randomUUID());
        newSession.setUpdatedAt(OffsetDateTime.now());
        when(sessionRepository.save(any(VoiceSession.class))).thenReturn(newSession);
        when(messageRepository.save(any())).thenAnswer(i -> {
            var msg = i.getArgument(0, com.magic.backend.tuffy.voice.entity.VoiceMessage.class);
            msg.setId(UUID.randomUUID());
            return msg;
        });
        when(interactionRepository.save(any())).thenAnswer(i -> {
            var interaction = i.getArgument(0, com.magic.backend.tuffy.voice.entity.VoiceInteraction.class);
            interaction.setId(UUID.randomUUID());
            return interaction;
        });

        // Act
        VoiceChatResponse response = voiceService.processVoiceChat(userId, request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getTranscript()).isEqualTo("Hello Tuffy");
        assertThat(response.getTuffyResponse()).isEqualTo("Hello User");
        assertThat(response.getDetectedMood()).isEqualTo(VoiceMood.HAPPY);
        
        verify(sessionRepository, times(2)).save(any(VoiceSession.class)); // 1 for create, 1 for update
        verify(messageRepository, times(2)).save(any());
        verify(interactionRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw error on unsupported audio format")
    void testUnsupportedFormat() {
        MockMultipartFile audioFile = new MockMultipartFile("audioData", "test.txt", "text/plain", new byte[]{1});
        VoiceChatRequest request = new VoiceChatRequest();
        request.setRelationshipId(relationshipId);
        request.setAudioData(audioFile);

        assertThatThrownBy(() -> voiceService.processVoiceChat(userId, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Unsupported audio format");
    }

    @Test
    @DisplayName("Should throw error on empty audio file")
    void testEmptyAudioFile() {
        MockMultipartFile audioFile = new MockMultipartFile("audioData", "test.webm", "audio/webm", new byte[0]);
        VoiceChatRequest request = new VoiceChatRequest();
        request.setRelationshipId(relationshipId);
        request.setAudioData(audioFile);

        assertThatThrownBy(() -> voiceService.processVoiceChat(userId, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Audio data is required");
    }
}
