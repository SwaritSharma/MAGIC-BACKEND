package com.magic.backend.chat;

import com.magic.backend.auth.security.JwtTokenProvider;
import com.magic.backend.auth.security.CustomUserDetailsService;
import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.config.JwtChannelInterceptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WebSocketIntegrationTest {

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @Mock
    private com.magic.backend.chat.repository.ConversationParticipantRepository participantRepository;

    @Mock
    private com.magic.backend.relationship.repository.MembershipRepository membershipRepository;

    @Mock
    private MessageChannel messageChannel;

    private JwtChannelInterceptor jwtChannelInterceptor;

    @BeforeEach
    void setUp() {
        jwtChannelInterceptor = new JwtChannelInterceptor(tokenProvider, userDetailsService, participantRepository, membershipRepository);
    }

    @Test
    void testChannelInterceptor_ConnectWithValidToken_Success() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String token = "valid-token";
        UserDetails userDetails = new UserPrincipal(userId, "test@example.com", "hash", Collections.emptyList(), true, Collections.emptyMap());

        when(tokenProvider.validateToken(token)).thenReturn(true);
        when(tokenProvider.getUserIdFromToken(token)).thenReturn(userId);
        when(userDetailsService.loadUserById(userId)).thenReturn(userDetails);

        // Build a CONNECT message with mutable STOMP headers
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.CONNECT);
        accessor.setNativeHeader("Authorization", "Bearer " + token);
        accessor.setLeaveMutable(true);
        
        Message<byte[]> message = MessageBuilder.createMessage(
                new byte[0], 
                accessor.getMessageHeaders()
        );

        // Act
        Message<?> intercepted = jwtChannelInterceptor.preSend(message, messageChannel);

        // Assert
        assertNotNull(intercepted);
        StompHeaderAccessor resultAccessor = StompHeaderAccessor.wrap(intercepted);
        assertNotNull(resultAccessor.getUser());
        assertTrue(resultAccessor.getUser() instanceof UsernamePasswordAuthenticationToken);
        UsernamePasswordAuthenticationToken auth = (UsernamePasswordAuthenticationToken) resultAccessor.getUser();
        assertEquals(userDetails, auth.getPrincipal());
    }

    @Test
    void testChannelInterceptor_ConnectWithInvalidToken_NoAuth() {
        // Arrange
        String token = "invalid-token";
        
        // Use lenient to prevent UnnecessaryStubbingException in case of any evaluation order checks
        lenient().when(tokenProvider.validateToken(token)).thenReturn(false);

        // Build a CONNECT message with mutable STOMP headers
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.CONNECT);
        accessor.setNativeHeader("Authorization", "Bearer " + token);
        accessor.setLeaveMutable(true);

        Message<byte[]> message = MessageBuilder.createMessage(
                new byte[0], 
                accessor.getMessageHeaders()
        );

        // Act
        Message<?> intercepted = jwtChannelInterceptor.preSend(message, messageChannel);

        // Assert
        assertNotNull(intercepted);
        StompHeaderAccessor resultAccessor = StompHeaderAccessor.wrap(intercepted);
        assertNull(resultAccessor.getUser());
    }
}
