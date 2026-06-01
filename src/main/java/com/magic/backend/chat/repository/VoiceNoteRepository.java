package com.magic.backend.chat.repository;

import com.magic.backend.chat.entity.VoiceNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VoiceNoteRepository extends JpaRepository<VoiceNote, UUID> {
    Optional<VoiceNote> findByMessageId(UUID messageId);
}
