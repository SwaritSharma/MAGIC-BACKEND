package com.magic.backend.tuffy.voice.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.relationship.service.RelationshipService;
import com.magic.backend.tuffy.voice.dto.VoiceChatRequest;
import com.magic.backend.tuffy.voice.dto.VoiceChatResponse;
import com.magic.backend.tuffy.voice.repository.VoiceSessionRepository;
import com.magic.backend.tuffy.voice.service.TuffyVoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Collections;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TuffyVoiceControllerTest {

    @Mock private TuffyVoiceService voiceService;
    @Mock private VoiceSessionRepository sessionRepository;
    @Mock private RelationshipService relationshipService;

    @InjectMocks
    private TuffyVoiceController controller;

    private UserPrincipal mockPrincipal;
    private UUID userId;
    private UUID relationshipId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        relationshipId = UUID.randomUUID();
        mockPrincipal = new UserPrincipal(userId, "test@example.com", "pass", Collections.emptyList(), true, Collections.emptyMap());
    }

    @Test
    @DisplayName("Should process chat via controller")
    void testChatEndpoint() {
        VoiceChatRequest req = new VoiceChatRequest();
        req.setRelationshipId(relationshipId);
        req.setAudioData(new MockMultipartFile("audio", new byte[]{1}));

        VoiceChatResponse mockResp = VoiceChatResponse.builder().tuffyResponse("Hi").build();
        when(voiceService.processVoiceChat(eq(userId), eq(req))).thenReturn(mockResp);

        ResponseEntity<VoiceChatResponse> res = controller.chat(mockPrincipal, req);

        assertThat(res.getStatusCode().value()).isEqualTo(200);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().getTuffyResponse()).isEqualTo("Hi");
    }

    @Test
    @DisplayName("Should get sessions and validate membership")
    void testGetSessions() {
        when(sessionRepository.findByUserIdAndRelationshipId(userId, relationshipId)).thenReturn(Collections.emptyList());

        ResponseEntity<?> res = controller.getSessions(mockPrincipal, relationshipId);

        assertThat(res.getStatusCode().value()).isEqualTo(200);
        verify(relationshipService).validateMembership(userId, relationshipId);
    }
}
