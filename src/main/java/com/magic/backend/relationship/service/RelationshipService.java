package com.magic.backend.relationship.service;

import com.magic.backend.common.exception.BusinessException;
import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.relationship.dto.RelationshipCreateRequest;
import com.magic.backend.relationship.dto.RelationshipResponse;
import com.magic.backend.relationship.entity.Membership;
import com.magic.backend.relationship.entity.MembershipRole;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.entity.RelationshipStatus;
import com.magic.backend.relationship.mapper.RelationshipMapper;
import com.magic.backend.relationship.repository.MembershipRepository;
import com.magic.backend.relationship.repository.RelationshipRepository;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.entity.UserProfile;
import com.magic.backend.user.repository.UserProfileRepository;
import com.magic.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RelationshipService {

    private final RelationshipRepository relationshipRepository;
    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final RelationshipMapper relationshipMapper;

    @Transactional
    public RelationshipResponse createRelationship(UUID currentUserId, RelationshipCreateRequest request) {
        User creator = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Creator user not found"));

        User partner = null;
        if (request.getPartnerEmail() != null && !request.getPartnerEmail().trim().isEmpty()) {
            partner = userRepository.findByEmail(request.getPartnerEmail())
                    .orElseThrow(() -> new ResourceNotFoundException("Partner user not found with email: " + request.getPartnerEmail() + ". They must sign up first!"));

            if (creator.getId().equals(partner.getId())) {
                throw new BusinessException("You cannot create a relationship with yourself.");
            }
            validateUserIsFree(partner.getId());
        }

        // Validate that creator is currently not in an active relationship
        validateUserIsFree(creator.getId());

        // Create new Relationship
        Relationship relationship = Relationship.builder()
                .name(request.getName())
                .status(RelationshipStatus.ACTIVE)
                .build();
        Relationship savedRelationship = relationshipRepository.save(relationship);

        // Create Creator Membership (ADMIN)
        Membership creatorMembership = Membership.builder()
                .relationship(savedRelationship)
                .user(creator)
                .role(MembershipRole.ADMIN)
                .build();
        membershipRepository.save(creatorMembership);

        // Create Partner Membership (PARTNER) if partner exists
        if (partner != null) {
            Membership partnerMembership = Membership.builder()
                    .relationship(savedRelationship)
                    .user(partner)
                    .role(MembershipRole.PARTNER)
                    .build();
            membershipRepository.save(partnerMembership);
            log.info("Relationship '{}' created between {} and {}", savedRelationship.getName(), creator.getEmail(), partner.getEmail());
        } else {
            log.info("Relationship '{}' created solo by {}", savedRelationship.getName(), creator.getEmail());
        }

        return enrichRelationshipResponse(relationshipMapper.toResponse(savedRelationship), savedRelationship, currentUserId);
    }

    @Transactional(readOnly = true)
    public RelationshipResponse getCurrentRelationship(UUID currentUserId) {
        List<Membership> memberships = membershipRepository.findByUserId(currentUserId);
        
        Relationship activeRelationship = memberships.stream()
                .map(Membership::getRelationship)
                .filter(r -> r.getStatus() == RelationshipStatus.ACTIVE)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No active relationship found for current user"));

        return enrichRelationshipResponse(relationshipMapper.toResponse(activeRelationship), activeRelationship, currentUserId);
    }

    @Transactional(readOnly = true)
    public RelationshipResponse getRelationship(UUID currentUserId, UUID relationshipId) {
        validateMembership(currentUserId, relationshipId);
        Relationship relationship = relationshipRepository.findById(relationshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Relationship not found: " + relationshipId));
        return enrichRelationshipResponse(relationshipMapper.toResponse(relationship), relationship, currentUserId);
    }

    @Transactional
    public RelationshipResponse updateRelationship(UUID currentUserId, UUID relationshipId, String newName) {
        validateMembership(currentUserId, relationshipId);
        
        Relationship relationship = relationshipRepository.findById(relationshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Relationship not found: " + relationshipId));

        if (relationship.getStatus() != RelationshipStatus.ACTIVE) {
            throw new BusinessException("Relationship is not active. Changes are not permitted.");
        }

        relationship.setName(newName);
        Relationship saved = relationshipRepository.save(relationship);
        log.info("Relationship ID {} name updated to '{}'", relationshipId, newName);
        return enrichRelationshipResponse(relationshipMapper.toResponse(saved), saved, currentUserId);
    }

    private RelationshipResponse enrichRelationshipResponse(RelationshipResponse response, Relationship relationship, UUID currentUserId) {
        List<Membership> memberships = membershipRepository.findByRelationshipId(relationship.getId());
        memberships.stream()
                .filter(m -> !m.getUser().getId().equals(currentUserId))
                .findFirst()
                .ifPresent(partnerMembership -> {
                    UUID partnerId = partnerMembership.getUser().getId();
                    response.setPartnerId(partnerId);
                    userProfileRepository.findByUserId(partnerId).ifPresent(profile -> {
                        response.setPartnerName(profile.getDisplayName());
                        response.setPartnerAvatarUrl(profile.getAvatarUrl());
                    });
                });
        return response;
    }

    public void validateMembership(UUID userId, UUID relationshipId) {
        boolean exists = membershipRepository.existsByRelationshipIdAndUserId(relationshipId, userId);
        if (!exists) {
            log.error("Access Denied: User {} is not a member of relationship {}", userId, relationshipId);
            throw new AccessDeniedException("You do not have access to this relationship.");
        }
    }

    private void validateUserIsFree(UUID userId) {
        List<Membership> memberships = membershipRepository.findByUserId(userId);
        boolean inActive = memberships.stream()
                .map(Membership::getRelationship)
                .anyMatch(r -> r.getStatus() == RelationshipStatus.ACTIVE);
        if (inActive) {
            throw new BusinessException("One or both users are already in an active relationship.");
        }
    }
}
