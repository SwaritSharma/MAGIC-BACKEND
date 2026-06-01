package com.magic.backend.relationship.service;

import com.magic.backend.common.exception.BusinessException;
import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.relationship.dto.RelationshipCreateRequest;
import com.magic.backend.relationship.dto.RelationshipResponse;
import com.magic.backend.relationship.entity.Membership;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.entity.RelationshipStatus;
import com.magic.backend.relationship.mapper.RelationshipMapper;
import com.magic.backend.relationship.repository.MembershipRepository;
import com.magic.backend.relationship.repository.RelationshipRepository;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RelationshipServiceTest {

    @Mock
    private RelationshipRepository relationshipRepository;
    @Mock
    private MembershipRepository membershipRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RelationshipMapper relationshipMapper;

    @InjectMocks
    private RelationshipService relationshipService;

    private User creator;
    private User partner;
    private UUID creatorId;
    private UUID partnerId;

    @BeforeEach
    void setUp() {
        creatorId = UUID.randomUUID();
        partnerId = UUID.randomUUID();

        creator = User.builder().email("creator@example.com").build();
        creator.setId(creatorId);

        partner = User.builder().email("partner@example.com").build();
        partner.setId(partnerId);
    }

    @Test
    void createRelationship_Success() {
        RelationshipCreateRequest request = RelationshipCreateRequest.builder()
                .name("Our Universe")
                .partnerEmail("partner@example.com")
                .build();

        Relationship rel = Relationship.builder().name("Our Universe").status(RelationshipStatus.ACTIVE).build();
        UUID relationshipId = UUID.randomUUID();
        rel.setId(relationshipId);

        when(userRepository.findById(creatorId)).thenReturn(Optional.of(creator));
        when(userRepository.findByEmail("partner@example.com")).thenReturn(Optional.of(partner));
        when(membershipRepository.findByUserId(any(UUID.class))).thenReturn(Collections.emptyList());
        when(relationshipRepository.save(any(Relationship.class))).thenReturn(rel);
        when(relationshipMapper.toResponse(any(Relationship.class))).thenReturn(
                RelationshipResponse.builder().id(relationshipId).name("Our Universe").status("ACTIVE").build()
        );

        RelationshipResponse response = relationshipService.createRelationship(creatorId, request);

        assertNotNull(response);
        assertEquals("Our Universe", response.getName());
        assertEquals("ACTIVE", response.getStatus());
        verify(membershipRepository, times(2)).save(any(Membership.class)); // 1 for creator, 1 for partner
    }

    @Test
    void createRelationship_SelfPartner_ThrowsException() {
        RelationshipCreateRequest request = RelationshipCreateRequest.builder()
                .name("Self relationship")
                .partnerEmail("creator@example.com")
                .build();

        when(userRepository.findById(creatorId)).thenReturn(Optional.of(creator));
        when(userRepository.findByEmail("creator@example.com")).thenReturn(Optional.of(creator));

        assertThrows(BusinessException.class, () -> relationshipService.createRelationship(creatorId, request));
    }

    @Test
    void createRelationship_PartnerAlreadyInRelationship_ThrowsException() {
        RelationshipCreateRequest request = RelationshipCreateRequest.builder()
                .name("Conflict")
                .partnerEmail("partner@example.com")
                .build();

        Relationship activeRel = Relationship.builder().status(RelationshipStatus.ACTIVE).build();
        Membership activeMembership = Membership.builder().relationship(activeRel).build();

        when(userRepository.findById(creatorId)).thenReturn(Optional.of(creator));
        when(userRepository.findByEmail("partner@example.com")).thenReturn(Optional.of(partner));
        when(membershipRepository.findByUserId(creatorId)).thenReturn(Collections.emptyList());
        when(membershipRepository.findByUserId(partnerId)).thenReturn(Collections.singletonList(activeMembership)); // Partner is busy!

        assertThrows(BusinessException.class, () -> relationshipService.createRelationship(creatorId, request));
    }

    @Test
    void getRelationship_Success() {
        UUID relationshipId = UUID.randomUUID();
        Relationship rel = Relationship.builder().name("Our Universe").status(RelationshipStatus.ACTIVE).build();
        rel.setId(relationshipId);

        when(membershipRepository.existsByRelationshipIdAndUserId(relationshipId, creatorId)).thenReturn(true);
        when(relationshipRepository.findById(relationshipId)).thenReturn(Optional.of(rel));
        when(relationshipMapper.toResponse(rel)).thenReturn(
                RelationshipResponse.builder().id(relationshipId).name("Our Universe").status("ACTIVE").build()
        );

        RelationshipResponse response = relationshipService.getRelationship(creatorId, relationshipId);

        assertNotNull(response);
        assertEquals("Our Universe", response.getName());
    }

    @Test
    void getRelationship_AccessDenied() {
        UUID relationshipId = UUID.randomUUID();

        when(membershipRepository.existsByRelationshipIdAndUserId(relationshipId, creatorId)).thenReturn(false);

        assertThrows(AccessDeniedException.class, () -> relationshipService.getRelationship(creatorId, relationshipId));
    }
}
