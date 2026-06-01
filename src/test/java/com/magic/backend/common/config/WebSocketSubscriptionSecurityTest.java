package com.magic.backend.common.config;

import com.magic.backend.auth.security.CustomUserDetailsService;
import com.magic.backend.auth.security.JwtTokenProvider;
import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.chat.repository.ConversationParticipantRepository;
import com.magic.backend.relationship.repository.MembershipRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebSocketSubscriptionSecurityTest {

    @Mock
    private JwtTokenProvider tokenProvider;
    @Mock
    private CustomUserDetailsService userDetailsService;
    @Mock
    private ConversationParticipantRepository participantRepository;
    @Mock
    private MembershipRepository membershipRepository;
    @Mock
    private MessageChannel messageChannel;

    @InjectMocks
    private JwtChannelInterceptor jwtChannelInterceptor;

    private UserPrincipal userPrincipal;
    private UsernamePasswordAuthenticationToken authentication;
    private UUID userId;
    private UUID conversationId;
    private UUID relationshipId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        conversationId = UUID.randomUUID();
        relationshipId = UUID.randomUUID();

        userPrincipal = new UserPrincipal(userId, "partner@example.com", "hash", Collections.emptyList(), true, Collections.emptyMap());
        authentication = new UsernamePasswordAuthenticationToken(userPrincipal, null, userPrincipal.getAuthorities());
    }

    @Test
    void testSubscribe_ConversationTopic_Success() {
        // Arrange
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        accessor.setDestination("/topic/conversations/" + conversationId + "/messages");
        accessor.setUser(authentication);
        accessor.setLeaveMutable(true);

        Message<byte[]> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());

        when(participantRepository.existsByConversationIdAndUserId(conversationId, userId)).thenReturn(true);

        // Act
        Message<?> result = jwtChannelInterceptor.preSend(message, messageChannel);

        // Assert
        assertNotNull(result);
        verify(participantRepository).existsByConversationIdAndUserId(conversationId, userId);
    }

    @Test
    void testSubscribe_ConversationTopic_Unauthorized_ThrowsException() {
        // Arrange
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        accessor.setDestination("/topic/conversations/" + conversationId + "/messages");
        accessor.setUser(authentication);
        accessor.setLeaveMutable(true);

        Message<byte[]> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());

        when(participantRepository.existsByConversationIdAndUserId(conversationId, userId)).thenReturn(false);

        // Act & Assert
        assertThrows(AccessDeniedException.class, 
                () -> jwtChannelInterceptor.preSend(message, messageChannel));
        verify(participantRepository).existsByConversationIdAndUserId(conversationId, userId);
    }

    @Test
    void testSubscribe_RelationshipTopic_Success() {
        // Arrange
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        accessor.setDestination("/topic/relationships/" + relationshipId + "/presence");
        accessor.setUser(authentication);
        accessor.setLeaveMutable(true);

        Message<byte[]> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());

        when(membershipRepository.existsByRelationshipIdAndUserId(relationshipId, userId)).thenReturn(true);

        // Act
        Message<?> result = jwtChannelInterceptor.preSend(message, messageChannel);

        // Assert
        assertNotNull(result);
        verify(membershipRepository).existsByRelationshipIdAndUserId(relationshipId, userId);
    }

    @Test
    void testSubscribe_RelationshipTopic_Unauthorized_ThrowsException() {
        // Arrange
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        accessor.setDestination("/topic/relationships/" + relationshipId + "/presence");
        accessor.setUser(authentication);
        accessor.setLeaveMutable(true);

        Message<byte[]> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());

        when(membershipRepository.existsByRelationshipIdAndUserId(relationshipId, userId)).thenReturn(false);

        // Act & Assert
        assertThrows(AccessDeniedException.class, 
                () -> jwtChannelInterceptor.preSend(message, messageChannel));
        verify(membershipRepository).existsByRelationshipIdAndUserId(relationshipId, userId);
    }

    @Test
    void testSubscribe_NoAuthentication_ThrowsException() {
        // Arrange
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        accessor.setDestination("/topic/conversations/" + conversationId + "/messages");
        accessor.setUser(null); // Unauthenticated
        accessor.setLeaveMutable(true);

        Message<byte[]> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());

        // Act & Assert
        assertThrows(AccessDeniedException.class, 
                () -> jwtChannelInterceptor.preSend(message, messageChannel));
        verify(participantRepository, never()).existsByConversationIdAndUserId(any(), any());
    }
}
