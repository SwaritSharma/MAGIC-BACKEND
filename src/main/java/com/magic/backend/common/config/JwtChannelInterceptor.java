package com.magic.backend.common.config;

import com.magic.backend.auth.security.JwtTokenProvider;
import com.magic.backend.auth.security.CustomUserDetailsService;
import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.chat.repository.ConversationParticipantRepository;
import com.magic.backend.relationship.repository.MembershipRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.security.Principal;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService userDetailsService;
    private final ConversationParticipantRepository participantRepository;
    private final MembershipRepository membershipRepository;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor != null) {
            if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                String authHeader = accessor.getFirstNativeHeader("Authorization");
                log.info("WebSocket CONNECT attempt received. Authorization header present: {}", StringUtils.hasText(authHeader));
                if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    try {
                        if (tokenProvider.validateToken(token)) {
                            UUID userId = tokenProvider.getUserIdFromToken(token);
                            UserDetails userDetails = userDetailsService.loadUserById(userId);
                            UsernamePasswordAuthenticationToken authentication =
                                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                            accessor.setUser(authentication);
                            // Set the security context for the current thread
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                            log.info("WebSocket connection successfully authenticated for user: {}", userDetails.getUsername());
                        } else {
                            log.warn("Invalid JWT token provided in WebSocket CONNECT Authorization header");
                        }
                    } catch (Exception e) {
                        log.error("Authentication check failed on WebSocket CONNECT frame", e);
                    }
                }
            } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
                String destination = accessor.getDestination();
                if (destination != null) {
                    Principal principal = accessor.getUser();
                    if (principal == null) {
                        log.error("Denying subscription to destination {}: User not authenticated", destination);
                        throw new AccessDeniedException("User is not authenticated");
                    }
                    UserPrincipal user = getPrincipal(principal);
                    if (user == null) {
                        log.error("Denying subscription to destination {}: Invalid user principal", destination);
                        throw new AccessDeniedException("Invalid user principal");
                    }

                    // Secure conversation-scoped topics
                    if (destination.startsWith("/topic/conversations/")) {
                        String sub = destination.substring("/topic/conversations/".length());
                        int nextSlash = sub.indexOf('/');
                        String uuidStr = nextSlash != -1 ? sub.substring(0, nextSlash) : sub;
                        try {
                            UUID conversationId = UUID.fromString(uuidStr);
                            boolean isMember = participantRepository.existsByConversationIdAndUserId(conversationId, user.getId());
                            if (!isMember) {
                                log.error("Access Denied: User {} attempted unauthorized subscription to {}", user.getId(), destination);
                                throw new AccessDeniedException("You do not have access to this conversation's events.");
                            }
                            log.info("Subscription to conversation topic {} authorized for user {}", destination, user.getEmail());
                        } catch (IllegalArgumentException e) {
                            log.error("Denying subscription to destination {}: Invalid conversation UUID format", destination);
                            throw new AccessDeniedException("Invalid conversation identifier.");
                        }
                    }

                    // Secure relationship-scoped topics
                    if (destination.startsWith("/topic/relationships/")) {
                        String sub = destination.substring("/topic/relationships/".length());
                        int nextSlash = sub.indexOf('/');
                        String uuidStr = nextSlash != -1 ? sub.substring(0, nextSlash) : sub;
                        try {
                            UUID relationshipId = UUID.fromString(uuidStr);
                            boolean isMember = membershipRepository.existsByRelationshipIdAndUserId(relationshipId, user.getId());
                            if (!isMember) {
                                log.error("Access Denied: User {} attempted unauthorized subscription to {}", user.getId(), destination);
                                throw new AccessDeniedException("You do not have access to this relationship's events.");
                            }
                            log.info("Subscription to relationship topic {} authorized for user {}", destination, user.getEmail());
                        } catch (IllegalArgumentException e) {
                            log.error("Denying subscription to destination {}: Invalid relationship UUID format", destination);
                            throw new AccessDeniedException("Invalid relationship identifier.");
                        }
                    }
                }
            }
        }
        return message;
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
