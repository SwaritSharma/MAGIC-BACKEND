package com.magic.backend.tuffy.voice.repository;

import com.magic.backend.tuffy.voice.entity.VoiceSession;
import com.magic.backend.tuffy.voice.entity.VoiceSessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VoiceSessionRepository extends JpaRepository<VoiceSession, UUID> {
    Optional<VoiceSession> findByUserIdAndSessionStatus(UUID userId, VoiceSessionStatus status);
    List<VoiceSession> findByRelationshipIdOrderByStartedAtDesc(UUID relationshipId);
    List<VoiceSession> findByUserIdAndRelationshipId(UUID userId, UUID relationshipId);
    Optional<VoiceSession> findByUserIdAndRelationshipIdAndSessionStatus(UUID userId, UUID relationshipId, VoiceSessionStatus status);
}
