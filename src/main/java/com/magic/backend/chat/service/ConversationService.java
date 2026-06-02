package com.magic.backend.chat.service;

import com.magic.backend.chat.dto.ConversationCreateRequest;
import com.magic.backend.chat.dto.ConversationResponse;
import com.magic.backend.chat.entity.Conversation;
import com.magic.backend.chat.entity.ConversationParticipant;
import com.magic.backend.chat.mapper.ConversationMapper;
import com.magic.backend.chat.repository.ConversationParticipantRepository;
import com.magic.backend.chat.repository.ConversationRepository;
import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.relationship.entity.Membership;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.repository.MembershipRepository;
import com.magic.backend.relationship.repository.RelationshipRepository;
import com.magic.backend.relationship.service.RelationshipService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;
    private final RelationshipRepository relationshipRepository;
    private final MembershipRepository membershipRepository;
    private final RelationshipService relationshipService;
    private final ConversationMapper conversationMapper;

    @Transactional
    public ConversationResponse createConversation(UUID currentUserId, ConversationCreateRequest request) {
        // Enforce relationship membership
        relationshipService.validateMembership(currentUserId, request.getRelationshipId());

        Relationship relationship = relationshipRepository.findById(request.getRelationshipId())
                .orElseThrow(() -> new ResourceNotFoundException("Relationship not found: " + request.getRelationshipId()));

        // Create Conversation
        Conversation conversation = Conversation.builder()
                .relationship(relationship)
                .type(request.getType())
                .build();
        Conversation saved = conversationRepository.save(conversation);

        // Fetch all relationship members and add them as conversation participants
        List<Membership> relMembers = membershipRepository.findAll().stream()
                .filter(m -> m.getRelationship().getId().equals(request.getRelationshipId()))
                .collect(Collectors.toList());

        for (Membership member : relMembers) {
            ConversationParticipant part = ConversationParticipant.builder()
                    .conversation(saved)
                    .user(member.getUser())
                    .build();
            participantRepository.save(part);
        }

        log.info("Conversation ID {} created for relationship {}", saved.getId(), request.getRelationshipId());
        return conversationMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ConversationResponse getConversation(UUID currentUserId, UUID conversationId) {
        validateConversationMembership(currentUserId, conversationId);
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found: " + conversationId));
        return conversationMapper.toResponse(conversation);
    }

    @Transactional(readOnly = true)
    public List<ConversationResponse> getConversationsForRelationship(UUID currentUserId, UUID relationshipId) {
        relationshipService.validateMembership(currentUserId, relationshipId);
        List<Conversation> conversations = conversationRepository.findByRelationshipId(relationshipId);
        return conversations.stream()
                .map(conversationMapper::toResponse)
                .collect(Collectors.toList());
    }

    public void validateConversationMembership(UUID userId, UUID conversationId) {
        boolean exists = participantRepository.existsByConversationIdAndUserId(conversationId, userId);
        if (!exists) {
            log.error("Access Denied: User {} is not a participant of conversation {}", userId, conversationId);
            throw new AccessDeniedException("You do not have access to this conversation.");
        }
    }

    private Membership creatorMembership(UUID relationshipId, UUID userId) {
        return membershipRepository.findByRelationshipIdAndUserId(relationshipId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("User membership not found"));
    }
}
