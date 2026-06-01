package com.magic.backend.tuffy.engine;

import com.magic.backend.diary.entity.DiaryEntry;
import com.magic.backend.diary.repository.DiaryEntryRepository;
import com.magic.backend.memory.entity.Memory;
import com.magic.backend.music.entity.FavoriteSong;
import com.magic.backend.music.repository.FavoriteSongRepository;
import com.magic.backend.relationship.entity.TimelineEvent;
import com.magic.backend.tuffy.entity.TuffyFact;
import com.magic.backend.user.entity.UserPreference;
import com.magic.backend.user.repository.UserPreferenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContextBuilderService {

    private final MemorySearchService memorySearchService;
    private final FactSearchService factSearchService;
    private final RelationshipKnowledgeService knowledgeService;
    private final DiaryEntryRepository diaryEntryRepository;
    private final FavoriteSongRepository favoriteSongRepository;
    private final UserPreferenceRepository userPreferenceRepository;

    public String buildContextPackage(UUID relationshipId, UUID userId, String userQuery) {
        log.info("Building context package for user {} in relationship {}", userId, relationshipId);
        
        StringBuilder context = new StringBuilder();
        context.append("### CONTEXT PACKAGE ###\n\n");

        // 1. User Preferences
        UserPreference pref = userPreferenceRepository.findByUserId(userId).orElse(null);
        if (pref != null) {
            context.append("USER PREFERENCES:\n");
            context.append("- Name: ").append(pref.getUser().getEmail()).append("\n");
            context.append("- Comm Style: ").append(pref.getCommunicationStyle()).append("\n");
            context.append("- Response Length: ").append(pref.getPreferredResponseLength()).append("\n\n");
        }

        // 2. Extracted Facts
        List<TuffyFact> facts = factSearchService.getAllFacts(relationshipId);
        if (!facts.isEmpty()) {
            context.append("RELATIONSHIP FACTS:\n");
            facts.forEach(f -> context.append("- ").append(f.getFact()).append("\n"));
            context.append("\n");
        }

        // 3. Relevant Memories (Keyword search if query has keywords, or just recent)
        List<Memory> memories = memorySearchService.getRecentMemories(relationshipId, 5);
        if (!memories.isEmpty()) {
            context.append("RECENT MEMORIES:\n");
            memories.forEach(m -> context.append("- ").append(m.getTitle()).append(" (").append(m.getMemoryDate()).append(")\n"));
            context.append("\n");
        }

        // 4. Timeline Events
        List<TimelineEvent> events = knowledgeService.getTimelineEvents(relationshipId);
        if (!events.isEmpty()) {
            context.append("TIMELINE MILESTONES:\n");
            events.forEach(e -> context.append("- ").append(e.getTitle()).append(" (").append(e.getEventDate()).append(")\n"));
            context.append("\n");
        }

        // 5. Recent Diary Moods
        List<DiaryEntry> diaries = diaryEntryRepository.findByAuthorId(userId, PageRequest.of(0, 3, Sort.by(Sort.Direction.DESC, "entryDate"))).getContent();
        if (!diaries.isEmpty()) {
            context.append("RECENT MOODS:\n");
            diaries.forEach(d -> context.append("- ").append(d.getMood()).append(" on ").append(d.getEntryDate()).append("\n"));
            context.append("\n");
        }

        return context.toString();
    }
}
