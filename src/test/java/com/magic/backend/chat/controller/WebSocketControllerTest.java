package com.magic.backend.chat.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.chat.dto.*;
import com.magic.backend.common.service.RedisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import java.security.Principal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebSocketControllerTest {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private RedisService redisService;

    @InjectMocks
    private WebSocketController webSocketController;

    private UserPrincipal userPrincipal;
    private Principal mockPrincipal;
    private UUID userId;
    private UUID conversationId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        conversationId = UUID.randomUUID();
        userPrincipal = new UserPrincipal(userId, "user@example.com", "hash", Collections.emptyList(), true, Collections.emptyMap());
        mockPrincipal = new UsernamePasswordAuthenticationToken(userPrincipal, null);
    }

    @Test
    void handleTyping_BroadcastsSuccess() {
        TypingRequest request = new TypingRequest(conversationId, true);

        webSocketController.handleTyping(request, mockPrincipal);

        ArgumentCaptor<TypingResponse> captor = ArgumentCaptor.forClass(TypingResponse.class);
        verify(messagingTemplate).convertAndSend(eq("/topic/conversations/" + conversationId + "/typing"), captor.capture());
        
        TypingResponse response = captor.getValue();
        assertEquals(conversationId, response.getConversationId());
        assertEquals(userId, response.getUserId());
        assertEquals("user@example.com", response.getEmail());
        assertTrue(response.isTyping());
    }

    @Test
    void handleRecording_BroadcastsSuccess() {
        RecordingRequest request = new RecordingRequest(conversationId, true);

        webSocketController.handleRecording(request, mockPrincipal);

        ArgumentCaptor<RecordingResponse> captor = ArgumentCaptor.forClass(RecordingResponse.class);
        verify(messagingTemplate).convertAndSend(eq("/topic/conversations/" + conversationId + "/recording"), captor.capture());
        
        RecordingResponse response = captor.getValue();
        assertEquals(conversationId, response.getConversationId());
        assertEquals(userId, response.getUserId());
        assertEquals("user@example.com", response.getEmail());
        assertTrue(response.isRecording());
    }

    @Test
    void handleSessionConnect_BroadcastsOnlinePresence() {
        // Build SessionConnectEvent mock
        Map<String, Object> sessionAttributes = new HashMap<>();
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.create();
        headerAccessor.setSessionId("session-123");
        headerAccessor.setUser(mockPrincipal);
        Message<byte[]> message = MessageBuilder.createMessage(new byte[0], headerAccessor.getMessageHeaders());

        SessionConnectEvent event = new SessionConnectEvent(this, message);

        webSocketController.handleSessionConnect(event);

        ArgumentCaptor<PresenceUpdate> captor = ArgumentCaptor.forClass(PresenceUpdate.class);
        verify(messagingTemplate).convertAndSend(eq("/topic/presence"), captor.capture());

        PresenceUpdate update = captor.getValue();
        assertEquals(userId, update.getUserId());
        assertEquals("user@example.com", update.getEmail());
        assertTrue(update.isOnline());
    }

    @Test
    void handleSessionDisconnect_BroadcastsOfflinePresenceAndCleansStates() {
        // Connect session first
        SimpMessageHeaderAccessor connectAccessor = SimpMessageHeaderAccessor.create();
        connectAccessor.setSessionId("session-123");
        connectAccessor.setUser(mockPrincipal);
        Message<byte[]> connectMsg = MessageBuilder.createMessage(new byte[0], connectAccessor.getMessageHeaders());
        webSocketController.handleSessionConnect(new SessionConnectEvent(this, connectMsg));

        // Mark user as typing and recording
        webSocketController.handleTyping(new TypingRequest(conversationId, true), mockPrincipal);
        webSocketController.handleRecording(new RecordingRequest(conversationId, true), mockPrincipal);

        reset(messagingTemplate);

        // Build SessionDisconnectEvent
        SimpMessageHeaderAccessor disconnectAccessor = SimpMessageHeaderAccessor.create();
        disconnectAccessor.setSessionId("session-123");
        disconnectAccessor.setUser(mockPrincipal);
        Message<byte[]> disconnectMsg = MessageBuilder.createMessage(new byte[0], disconnectAccessor.getMessageHeaders());

        SessionDisconnectEvent disconnectEvent = new SessionDisconnectEvent(this, disconnectMsg, "session-123", null);

        webSocketController.handleSessionDisconnect(disconnectEvent);

        // Verify Typing broadcasted false
        verify(messagingTemplate).convertAndSend(eq("/topic/conversations/" + conversationId + "/typing"), any(TypingResponse.class));
        // Verify Recording broadcasted false
        verify(messagingTemplate).convertAndSend(eq("/topic/conversations/" + conversationId + "/recording"), any(RecordingResponse.class));
        // Verify Presence offline broadcasted
        verify(messagingTemplate).convertAndSend(eq("/topic/presence"), any(PresenceUpdate.class));
    }
}
