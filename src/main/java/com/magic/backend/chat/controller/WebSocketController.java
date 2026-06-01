package com.magic.backend.chat.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.chat.dto.PresenceUpdate;
import com.magic.backend.chat.dto.RecordingRequest;
import com.magic.backend.chat.dto.RecordingResponse;
import com.magic.backend.chat.dto.TypingRequest;
import com.magic.backend.chat.dto.TypingResponse;
import com.magic.backend.common.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import java.security.Principal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final RedisService redisService;

    // Track active connection sessions locally on this node's JVM
    private final Map<String, UserPrincipal> sessionUserMap = new ConcurrentHashMap<>();

    // Keep track of which conversations a user is currently typing/recording in locally for quick sweeps
    private final Map<UUID, UUID> localUserTypingMap = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> localUserRecordingMap = new ConcurrentHashMap<>();

    @MessageMapping("/chat/typing")
    public void handleTyping(TypingRequest request, Principal principal) {
        UserPrincipal user = getPrincipal(principal);
        if (user == null) return;

        log.debug("User {} typing status in conversation {}: {}", user.getEmail(), request.getConversationId(), request.isTyping());

        String redisKey = "typing:" + request.getConversationId() + ":" + user.getId();
        if (request.isTyping()) {
            localUserTypingMap.put(user.getId(), request.getConversationId());
            // Store active typing flag with a 10-second TTL
            redisService.set(redisKey, true, 10);
        } else {
            localUserTypingMap.remove(user.getId());
            redisService.delete(redisKey);
        }

        TypingResponse response = TypingResponse.builder()
                .conversationId(request.getConversationId())
                .userId(user.getId())
                .email(user.getEmail())
                .typing(request.isTyping())
                .build();

        messagingTemplate.convertAndSend("/topic/conversations/" + request.getConversationId() + "/typing", response);
    }

    @MessageMapping("/chat/recording")
    public void handleRecording(RecordingRequest request, Principal principal) {
        UserPrincipal user = getPrincipal(principal);
        if (user == null) return;

        log.debug("User {} recording status in conversation {}: {}", user.getEmail(), request.getConversationId(), request.isRecording());

        String redisKey = "recording:" + request.getConversationId() + ":" + user.getId();
        if (request.isRecording()) {
            localUserRecordingMap.put(user.getId(), request.getConversationId());
            // Store active voice recording indicator with a 15-second TTL
            redisService.set(redisKey, true, 15);
        } else {
            localUserRecordingMap.remove(user.getId());
            redisService.delete(redisKey);
        }

        RecordingResponse response = RecordingResponse.builder()
                .conversationId(request.getConversationId())
                .userId(user.getId())
                .email(user.getEmail())
                .recording(request.isRecording())
                .build();

        messagingTemplate.convertAndSend("/topic/conversations/" + request.getConversationId() + "/recording", response);
    }

    @EventListener
    public void handleSessionConnect(SessionConnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Principal principal = accessor.getUser();
        String sessionId = accessor.getSessionId();

        UserPrincipal user = getPrincipal(principal);
        if (user != null && sessionId != null) {
            sessionUserMap.put(sessionId, user);
            
            // Set user presence globally in Redis
            redisService.set("presence:" + user.getId(), true);
            log.info("WebSocket Session Connected. SessionId: {}, User: {}", sessionId, user.getEmail());

            PresenceUpdate update = PresenceUpdate.builder()
                    .userId(user.getId())
                    .email(user.getEmail())
                    .online(true)
                    .build();

            messagingTemplate.convertAndSend("/topic/presence", update);
        }
    }

    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        String sessionId = event.getSessionId();
        if (sessionId == null) return;

        UserPrincipal user = sessionUserMap.remove(sessionId);
        if (user != null) {
            log.info("WebSocket Session Disconnected. SessionId: {}, User: {}", sessionId, user.getEmail());

            // Check if user has other active sessions locally on this node
            boolean hasOtherSessions = sessionUserMap.values().stream()
                    .anyMatch(u -> u.getId().equals(user.getId()));

            if (!hasOtherSessions) {
                // Delete user presence globally in Redis
                redisService.delete("presence:" + user.getId());

                // Cleanup active typing state in Redis
                UUID typingConversationId = localUserTypingMap.remove(user.getId());
                if (typingConversationId != null) {
                    redisService.delete("typing:" + typingConversationId + ":" + user.getId());
                    messagingTemplate.convertAndSend("/topic/conversations/" + typingConversationId + "/typing",
                            TypingResponse.builder()
                                    .conversationId(typingConversationId)
                                    .userId(user.getId())
                                    .email(user.getEmail())
                                    .typing(false)
                                    .build());
                }

                // Cleanup active recording state in Redis
                UUID recordingConversationId = localUserRecordingMap.remove(user.getId());
                if (recordingConversationId != null) {
                    redisService.delete("recording:" + recordingConversationId + ":" + user.getId());
                    messagingTemplate.convertAndSend("/topic/conversations/" + recordingConversationId + "/recording",
                            RecordingResponse.builder()
                                    .conversationId(recordingConversationId)
                                    .userId(user.getId())
                                    .email(user.getEmail())
                                    .recording(false)
                                    .build());
                }

                // Broadcast presence offline
                PresenceUpdate update = PresenceUpdate.builder()
                        .userId(user.getId())
                        .email(user.getEmail())
                        .online(false)
                        .build();

                messagingTemplate.convertAndSend("/topic/presence", update);
            }
        }
    }

    private UserPrincipal getPrincipal(Principal principal) {
        if (principal instanceof UsernamePasswordAuthenticationToken auth) {
            if (auth.getPrincipal() instanceof UserPrincipal userPrincipal) {
                return userPrincipal;
            }
        }
        return null;
    }
}
