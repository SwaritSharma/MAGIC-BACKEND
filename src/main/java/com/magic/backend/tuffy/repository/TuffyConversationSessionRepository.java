package com.magic.backend.tuffy.repository;

import com.magic.backend.tuffy.entity.TuffyConversationSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TuffyConversationSessionRepository extends JpaRepository<TuffyConversationSession, UUID> {
    Page<TuffyConversationSession> findByRelationshipIdAndUserId(UUID relationshipId, UUID userId, Pageable pageable);
    Optional<TuffyConversationSession> findFirstByRelationshipIdAndUserIdAndIsActiveTrueOrderByLastMessageAtDesc(UUID relationshipId, UUID userId);
}
