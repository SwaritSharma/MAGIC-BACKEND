package com.magic.backend.tuffy.voice.repository;

import com.magic.backend.tuffy.voice.entity.VoicePreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface VoicePreferenceRepository extends JpaRepository<VoicePreference, UUID> {
    Optional<VoicePreference> findByUserId(UUID userId);
}
