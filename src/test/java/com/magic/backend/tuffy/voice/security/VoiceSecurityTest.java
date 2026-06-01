package com.magic.backend.tuffy.voice.security;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.relationship.service.RelationshipService;
import com.magic.backend.tuffy.voice.controller.TuffyVoiceController;
import com.magic.backend.tuffy.voice.dto.VoiceChatRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Collections;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class VoiceSecurityTest {

    @Mock
    private RelationshipService relationshipService;

    @InjectMocks
    private TuffyVoiceController controller;

    private UserPrincipal principal;
    private UUID userId;
    private UUID unownedRelationshipId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        unownedRelationshipId = UUID.randomUUID();
        principal = new UserPrincipal(userId, "test@example.com", "pass", Collections.emptyList(), true, Collections.emptyMap());
    }

    @Test
    @DisplayName("Should block cross-relationship access in get sessions")
    void testCrossRelationshipAccessGetSessions() {
        doThrow(new AccessDeniedException("Access Denied"))
                .when(relationshipService).validateMembership(userId, unownedRelationshipId);

        assertThatThrownBy(() -> controller.getSessions(principal, unownedRelationshipId))
                .isInstanceOf(AccessDeniedException.class);
    }
}
