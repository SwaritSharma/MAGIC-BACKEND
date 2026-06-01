package com.magic.backend.tuffy.voice.repository;

import com.magic.backend.tuffy.voice.entity.VoiceMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface VoiceMessageRepository extends JpaRepository<VoiceMessage, UUID> {
    List<VoiceMessage> findBySessionIdOrderByCreatedAtAsc(UUID sessionId);
    Page<VoiceMessage> findBySessionId(UUID sessionId, Pageable pageable);
}
