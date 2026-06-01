package com.magic.backend.diary.service;

import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.diary.dto.DiaryCalendarResponse;
import com.magic.backend.diary.dto.DiaryEntryRequest;
import com.magic.backend.diary.dto.DiaryEntryResponse;
import com.magic.backend.diary.entity.DiaryEntry;
import com.magic.backend.diary.entity.Mood;
import com.magic.backend.diary.mapper.DiaryMapper;
import com.magic.backend.diary.repository.DiaryEntryRepository;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DiaryEntryServiceTest {

    @Mock
    private DiaryEntryRepository diaryEntryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private DiaryMapper diaryMapper;
    @Mock
    private com.magic.backend.music.service.SpotifyService spotifyService;

    @InjectMocks
    private DiaryEntryService diaryEntryService;

    private UUID authorId;
    private UUID entryId;
    private User author;
    private DiaryEntry diaryEntry;

    @BeforeEach
    void setUp() {
        authorId = UUID.randomUUID();
        entryId = UUID.randomUUID();
        author = User.builder().email("author@example.com").build();
        author.setId(authorId);

        diaryEntry = DiaryEntry.builder()
                .content("Deep thoughts")
                .mood(Mood.CALM)
                .isFavorite(false)
                .entryDate(LocalDate.now())
                .author(author)
                .build();
        diaryEntry.setId(entryId);
    }

    @Test
    void createEntry_Success() {
        DiaryEntryRequest request = DiaryEntryRequest.builder()
                .content("Deep thoughts")
                .mood(Mood.CALM)
                .entryDate(LocalDate.now())
                .moodIntensity(7)
                .build();

        DiaryEntryResponse mockResponse = DiaryEntryResponse.builder()
                .id(entryId)
                .authorId(authorId)
                .content("Deep thoughts")
                .mood(Mood.CALM)
                .entryDate(LocalDate.now())
                .moodIntensity(7)
                .build();

        when(userRepository.findById(authorId)).thenReturn(Optional.of(author));
        when(diaryEntryRepository.save(any(DiaryEntry.class))).thenReturn(diaryEntry);
        when(diaryMapper.toResponse(any(DiaryEntry.class))).thenReturn(mockResponse);

        DiaryEntryResponse result = diaryEntryService.createEntry(authorId, request);

        assertNotNull(result);
        assertEquals("Deep thoughts", result.getContent());
        verify(diaryEntryRepository).save(any(DiaryEntry.class));
    }

    @Test
    void getEntryById_Success() {
        DiaryEntryResponse mockResponse = DiaryEntryResponse.builder()
                .id(entryId)
                .authorId(authorId)
                .content("Deep thoughts")
                .mood(Mood.CALM)
                .build();

        when(diaryEntryRepository.findById(entryId)).thenReturn(Optional.of(diaryEntry));
        when(diaryMapper.toResponse(diaryEntry)).thenReturn(mockResponse);

        DiaryEntryResponse result = diaryEntryService.getEntryById(authorId, entryId);

        assertNotNull(result);
        assertEquals("Deep thoughts", result.getContent());
    }

    @Test
    void getEntryById_AccessDenied_ThrowsResourceNotFound() {
        UUID strangerId = UUID.randomUUID();

        when(diaryEntryRepository.findById(entryId)).thenReturn(Optional.of(diaryEntry));

        // Attempting to read using a stranger's ID must fail
        assertThrows(ResourceNotFoundException.class, () -> diaryEntryService.getEntryById(strangerId, entryId));
        verify(diaryMapper, never()).toResponse(any());
    }

    @Test
    void searchEntries_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<DiaryEntry> page = new PageImpl<>(List.of(diaryEntry));

        when(diaryEntryRepository.findByAuthorIdAndContentContainingIgnoreCase(authorId, "thoughts", pageable)).thenReturn(page);
        when(diaryMapper.toResponse(diaryEntry)).thenReturn(DiaryEntryResponse.builder().content("Deep thoughts").build());

        Page<DiaryEntryResponse> result = diaryEntryService.searchEntries(authorId, "thoughts", pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Deep thoughts", result.getContent().get(0).getContent());
    }

    @Test
    void getCalendarEntries_Success() {
        LocalDate start = LocalDate.now().minusDays(5);
        LocalDate end = LocalDate.now().plusDays(5);

        when(diaryEntryRepository.findByAuthorIdAndEntryDateBetween(authorId, start, end)).thenReturn(List.of(diaryEntry));
        when(diaryMapper.toCalendarResponse(diaryEntry)).thenReturn(DiaryCalendarResponse.builder().mood(Mood.CALM).build());

        List<DiaryCalendarResponse> result = diaryEntryService.getCalendarEntries(authorId, start, end);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Mood.CALM, result.get(0).getMood());
    }
}
