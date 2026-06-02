package com.magic.backend.relationship.repository;

import com.magic.backend.relationship.entity.Membership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MembershipRepository extends JpaRepository<Membership, UUID> {
    List<Membership> findByUserId(UUID userId);
    Optional<Membership> findByRelationshipIdAndUserId(UUID relationshipId, UUID userId);
    List<Membership> findByRelationshipId(UUID relationshipId);
    boolean existsByRelationshipIdAndUserId(UUID relationshipId, UUID userId);
}
