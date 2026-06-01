package com.magic.backend.tuffy.engine;

import com.magic.backend.diary.entity.DiaryEntry;
import com.magic.backend.memory.entity.Memory;
import com.magic.backend.music.entity.Song;
import com.magic.backend.relationship.entity.RelationshipActivity;
import com.magic.backend.tuffy.entity.TuffyFact;
import com.magic.backend.tuffy.entity.TuffyFactSourceType;
import com.magic.backend.tuffy.entity.TuffyFactType;
import com.magic.backend.tuffy.repository.TuffyFactRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FactExtractionEngine {

    private final TuffyFactRepository factRepository;

    @Async
    public void processMemory(Memory memory) {
        log.info("Processing Memory {} for fact extraction", memory.getId());
        // MVP: Rule-based extraction (will be replaced by AI later)
        String factStr = String.format("Created memory titled '%s' on %s", memory.getTitle(), memory.getMemoryDate());
        
        saveFact(memory.getRelationship().getId(), memory.getCreatedBy().getId(), factStr, 
                 TuffyFactType.MEMORY, TuffyFactSourceType.MEMORY, memory.getId());
    }

    @Async
    public void processDiaryEntry(DiaryEntry entry, UUID relationshipId) {
        log.info("Processing DiaryEntry {} for fact extraction", entry.getId());
        String factStr = String.format("Recorded mood '%s' on %s", entry.getMood(), entry.getEntryDate());
        
        saveFact(relationshipId, entry.getAuthor().getId(), factStr, 
                 TuffyFactType.DIARY, TuffyFactSourceType.DIARY, entry.getId());
    }

    @Async
    public void processSong(Song song, UUID relationshipId, UUID userId) {
        log.info("Processing Song {} for fact extraction", song.getId());
        String factStr = String.format("Listens to %s by %s", song.getTitle(), song.getArtistName());
        
        saveFact(relationshipId, userId, factStr, 
                 TuffyFactType.MUSIC, TuffyFactSourceType.MUSIC, song.getId());
    }

    @Async
    public void processActivity(RelationshipActivity activity) {
        log.info("Processing Activity {} for fact extraction", activity.getId());
        String factStr = String.format("Performed activity '%s'", activity.getActivityType());
        
        saveFact(activity.getRelationship().getId(), activity.getActor().getId(), factStr, 
                 TuffyFactType.BEHAVIOR, TuffyFactSourceType.ACTIVITY, activity.getId());
    }

    private void saveFact(UUID relationshipId, UUID userId, String fact, TuffyFactType type, TuffyFactSourceType sourceType, UUID sourceId) {
        com.magic.backend.relationship.entity.Relationship rel = new com.magic.backend.relationship.entity.Relationship();
        rel.setId(relationshipId);
        
        com.magic.backend.user.entity.User usr = null;
        if (userId != null) {
            usr = new com.magic.backend.user.entity.User();
            usr.setId(userId);
        }
        
        TuffyFact tuffyFact = TuffyFact.builder()
                .relationship(rel)
                .user(usr)
                .fact(fact)
                .factType(type)
                .sourceType(sourceType)
                .sourceReferenceId(sourceId)
                .confidence(0.9)
                .build();
        factRepository.save(tuffyFact);
    }
}
