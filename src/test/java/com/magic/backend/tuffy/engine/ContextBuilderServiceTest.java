package com.magic.backend.tuffy.engine;

import com.magic.backend.diary.entity.DiaryEntry;
import com.magic.backend.diary.entity.Mood;
import com.magic.backend.diary.repository.DiaryEntryRepository;
import com.magic.backend.memory.entity.Memory;
import com.magic.backend.memory.repository.MemoryRepository;
import com.magic.backend.music.repository.FavoriteSongRepository;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.entity.TimelineEvent;
import com.magic.backend.relationship.repository.TimelineEventRepository;
import com.magic.backend.tuffy.entity.TuffyFact;
import com.magic.backend.tuffy.entity.TuffyFactType;
import com.magic.backend.tuffy.repository.TuffyFactRepository;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.entity.UserPreference;
import com.magic.backend.user.repository.UserPreferenceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContextBuilderServiceTest {

    @Mock private MemorySearchService memorySearchService;
    @Mock private FactSearchService factSearchService;
    @Mock private RelationshipKnowledgeService knowledgeService;
    @Mock private DiaryEntryRepository diaryEntryRepository;
    @Mock private FavoriteSongRepository favoriteSongRepository;
    @Mock private UserPreferenceRepository userPreferenceRepository;

    @InjectMocks
    private ContextBuilderService contextBuilderService;

    private UUID relationshipId;
    private UUID userId;
    private User user;

    @BeforeEach
    void setUp() {
        relationshipId = UUID.randomUUID();
        userId = UUID.randomUUID();
        user = new User();
        user.setId(userId);
        user.setEmail("testuser@magic.app");
    }

    @Test
    @DisplayName("Context package includes user preferences when present")
    void buildContextPackage_includesPreferences() {
        UserPreference pref = new UserPreference();
        pref.setUser(user);
        pref.setCommunicationStyle("FRIENDLY");
        pref.setPreferredResponseLength("SHORT");

        when(userPreferenceRepository.findByUserId(userId)).thenReturn(Optional.of(pref));
        when(factSearchService.getAllFacts(relationshipId)).thenReturn(List.of());
        when(memorySearchService.getRecentMemories(eq(relationshipId), any(Integer.class))).thenReturn(List.of());
        when(knowledgeService.getTimelineEvents(relationshipId)).thenReturn(List.of());
        when(diaryEntryRepository.findByAuthorId(eq(userId), any(Pageable.class))).thenReturn(Page.empty());

        String context = contextBuilderService.buildContextPackage(relationshipId, userId, "hello");

        assertThat(context).contains("USER PREFERENCES:");
        assertThat(context).contains("Comm Style: FRIENDLY");
        assertThat(context).contains("Response Length: SHORT");
    }

    @Test
    @DisplayName("Context package includes relationship facts")
    void buildContextPackage_includesFacts() {
        TuffyFact fact = TuffyFact.builder()
                .fact("Favorite song is Yellow by Coldplay")
                .factType(TuffyFactType.MUSIC)
                .build();

        when(userPreferenceRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(factSearchService.getAllFacts(relationshipId)).thenReturn(List.of(fact));
        when(memorySearchService.getRecentMemories(eq(relationshipId), any(Integer.class))).thenReturn(List.of());
        when(knowledgeService.getTimelineEvents(relationshipId)).thenReturn(List.of());
        when(diaryEntryRepository.findByAuthorId(eq(userId), any(Pageable.class))).thenReturn(Page.empty());

        String context = contextBuilderService.buildContextPackage(relationshipId, userId, "what song?");

        assertThat(context).contains("RELATIONSHIP FACTS:");
        assertThat(context).contains("Favorite song is Yellow by Coldplay");
    }

    @Test
    @DisplayName("Context package includes recent memories")
    void buildContextPackage_includesMemories() {
        Relationship rel = new Relationship();
        rel.setId(relationshipId);
        Memory memory = new Memory();
        memory.setTitle("Trip to Shimla");
        memory.setMemoryDate(LocalDate.of(2025, 1, 15));
        memory.setRelationship(rel);

        when(userPreferenceRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(factSearchService.getAllFacts(relationshipId)).thenReturn(List.of());
        when(memorySearchService.getRecentMemories(eq(relationshipId), any(Integer.class))).thenReturn(List.of(memory));
        when(knowledgeService.getTimelineEvents(relationshipId)).thenReturn(List.of());
        when(diaryEntryRepository.findByAuthorId(eq(userId), any(Pageable.class))).thenReturn(Page.empty());

        String context = contextBuilderService.buildContextPackage(relationshipId, userId, "trip");

        assertThat(context).contains("RECENT MEMORIES:");
        assertThat(context).contains("Trip to Shimla");
    }

    @Test
    @DisplayName("Context package includes timeline milestones")
    void buildContextPackage_includesTimeline() {
        TimelineEvent event = new TimelineEvent();
        event.setTitle("First Date");
        event.setEventDate(LocalDate.of(2024, 6, 10));

        when(userPreferenceRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(factSearchService.getAllFacts(relationshipId)).thenReturn(List.of());
        when(memorySearchService.getRecentMemories(eq(relationshipId), any(Integer.class))).thenReturn(List.of());
        when(knowledgeService.getTimelineEvents(relationshipId)).thenReturn(List.of(event));
        when(diaryEntryRepository.findByAuthorId(eq(userId), any(Pageable.class))).thenReturn(Page.empty());

        String context = contextBuilderService.buildContextPackage(relationshipId, userId, "first date");

        assertThat(context).contains("TIMELINE MILESTONES:");
        assertThat(context).contains("First Date");
    }

    @Test
    @DisplayName("Context package includes recent diary moods")
    void buildContextPackage_includesMoods() {
        DiaryEntry entry = new DiaryEntry();
        entry.setMood(Mood.HAPPY);
        entry.setEntryDate(LocalDate.now());

        Page<DiaryEntry> diaryPage = new PageImpl<>(List.of(entry));

        when(userPreferenceRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(factSearchService.getAllFacts(relationshipId)).thenReturn(List.of());
        when(memorySearchService.getRecentMemories(eq(relationshipId), any(Integer.class))).thenReturn(List.of());
        when(knowledgeService.getTimelineEvents(relationshipId)).thenReturn(List.of());
        when(diaryEntryRepository.findByAuthorId(eq(userId), any(Pageable.class))).thenReturn(diaryPage);

        String context = contextBuilderService.buildContextPackage(relationshipId, userId, "how am I?");

        assertThat(context).contains("RECENT MOODS:");
        assertThat(context).contains("HAPPY");
    }

    @Test
    @DisplayName("Context package handles empty data gracefully")
    void buildContextPackage_emptyData() {
        when(userPreferenceRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(factSearchService.getAllFacts(relationshipId)).thenReturn(List.of());
        when(memorySearchService.getRecentMemories(eq(relationshipId), any(Integer.class))).thenReturn(List.of());
        when(knowledgeService.getTimelineEvents(relationshipId)).thenReturn(List.of());
        when(diaryEntryRepository.findByAuthorId(eq(userId), any(Pageable.class))).thenReturn(Page.empty());

        String context = contextBuilderService.buildContextPackage(relationshipId, userId, "hi");

        assertThat(context).contains("### CONTEXT PACKAGE ###");
        assertThat(context).doesNotContain("USER PREFERENCES:");
        assertThat(context).doesNotContain("RELATIONSHIP FACTS:");
    }
}
