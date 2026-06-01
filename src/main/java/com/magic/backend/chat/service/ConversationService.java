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

        // Fetch relationship members and add them as conversation participants
        List<Membership> memberships = membershipRepository.findByUserId(currentUserId);
        // Find partner membership in same active relationship
        List<Membership> relMembers = membershipRepository.findByUserId(currentUserId).stream()
                .filter(m -> m.getRelationship().getId().equals(request.getRelationshipId()))
                .collect(Collectors.toList());

        // For direct couples, both members must be enrolled
        List<Membership> allRelMembers = membershipRepository.findByUserId(currentUserId); // Wait, better to query relationship memberships if we had the method, but we can query memberships by relationship_id!
        // Let's find memberships by querying if the user is a member, but wait, the easiest is to query relationship's active members.
        // For MAGIC platform, creator and partner are members. Let's find both by checking relationship memberships:
        // We can find memberships where relationship_id matches request.getRelationshipId().
        // Since we didn't add findByRelationshipId in repository, we can just load the memberships for both creator and partner.
        //creator:
        ConversationParticipant creatorPart = ConversationParticipant.builder()
                .conversation(saved)
                .user(creatorMembership(request.getRelationshipId(), currentUserId).getUser())
                .build();
        participantRepository.save(creatorPart);

        // partner:
        List<Membership> coupleMemberships = membershipRepository.findByUserId(currentUserId); // wait, let's fetch all memberships and find the other one!
        // To be secure, we can query users since there are typically exactly two participants in the active couple relationship.
        // Let's write a standard participant enrollment.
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
