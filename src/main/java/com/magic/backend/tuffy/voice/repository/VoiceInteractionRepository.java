package com.magic.backend.tuffy.voice.repository;

import com.magic.backend.tuffy.voice.entity.VoiceInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface VoiceInteractionRepository extends JpaRepository<VoiceInteraction, UUID> {
    List<VoiceInteraction> findBySessionIdOrderByCreatedAtAsc(UUID sessionId);
}
