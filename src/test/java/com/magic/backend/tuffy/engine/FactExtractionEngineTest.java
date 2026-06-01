package com.magic.backend.tuffy.engine;

import com.magic.backend.memory.entity.Memory;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.tuffy.entity.TuffyFact;
import com.magic.backend.tuffy.entity.TuffyFactSourceType;
import com.magic.backend.tuffy.entity.TuffyFactType;
import com.magic.backend.tuffy.repository.TuffyFactRepository;
import com.magic.backend.user.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class FactExtractionEngineTest {

    @Mock
    private TuffyFactRepository factRepository;

    @InjectMocks
    private FactExtractionEngine factExtractionEngine;

    @Test
    @DisplayName("processMemory extracts fact with correct title and date")
    void processMemory_extractsFact() {
        Relationship rel = new Relationship();
        rel.setId(UUID.randomUUID());
        User creator = new User();
        creator.setId(UUID.randomUUID());

        Memory memory = new Memory();
        memory.setId(UUID.randomUUID());
        memory.setTitle("Trip to Shimla");
        memory.setMemoryDate(LocalDate.of(2025, 1, 15));
        memory.setRelationship(rel);
        memory.setCreatedBy(creator);

        factExtractionEngine.processMemory(memory);

        ArgumentCaptor<TuffyFact> captor = ArgumentCaptor.forClass(TuffyFact.class);
        verify(factRepository).save(captor.capture());

        TuffyFact saved = captor.getValue();
        assertThat(saved.getFact()).contains("Trip to Shimla");
        assertThat(saved.getFact()).contains("2025-01-15");
        assertThat(saved.getFactType()).isEqualTo(TuffyFactType.MEMORY);
        assertThat(saved.getSourceType()).isEqualTo(TuffyFactSourceType.MEMORY);
        assertThat(saved.getRelationship().getId()).isEqualTo(rel.getId());
        assertThat(saved.getUser().getId()).isEqualTo(creator.getId());
        assertThat(saved.getConfidence()).isEqualTo(0.9);
    }

    @Test
    @DisplayName("processSong extracts fact with song title and artist")
    void processSong_extractsFact() {
        com.magic.backend.music.entity.Song song = new com.magic.backend.music.entity.Song();
        song.setId(UUID.randomUUID());
        song.setTitle("Yellow");
        song.setArtistName("Coldplay");

        UUID relId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        factExtractionEngine.processSong(song, relId, userId);

        ArgumentCaptor<TuffyFact> captor = ArgumentCaptor.forClass(TuffyFact.class);
        verify(factRepository).save(captor.capture());

        TuffyFact saved = captor.getValue();
        assertThat(saved.getFact()).contains("Yellow");
        assertThat(saved.getFact()).contains("Coldplay");
        assertThat(saved.getFactType()).isEqualTo(TuffyFactType.MUSIC);
        assertThat(saved.getSourceType()).isEqualTo(TuffyFactSourceType.MUSIC);
    }
}
