package com.magic.backend.diary.service;

import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.diary.dto.DiaryCalendarResponse;
import com.magic.backend.diary.dto.DiaryEntryRequest;
import com.magic.backend.diary.dto.DiaryEntryResponse;
import com.magic.backend.diary.entity.DiaryEntry;
import com.magic.backend.diary.mapper.DiaryMapper;
import com.magic.backend.diary.repository.DiaryEntryRepository;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.repository.UserRepository;
import com.magic.backend.music.service.SpotifyService;
import com.magic.backend.music.entity.Song;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiaryEntryService {

    private final DiaryEntryRepository diaryEntryRepository;
    private final UserRepository userRepository;
    private final DiaryMapper diaryMapper;
    private final SpotifyService spotifyService;

    @Transactional
    public DiaryEntryResponse createEntry(UUID currentUserId, DiaryEntryRequest request) {
        User author = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        DiaryEntry entry = DiaryEntry.builder()
                .author(author)
                .content(request.getContent())
                .mood(request.getMood())
                .tags(diaryMapper.listToString(request.getTags()))
                .isFavorite(request.isFavorite())
                .entryDate(request.getEntryDate())
                .moodIntensity(request.getMoodIntensity() != null ? request.getMoodIntensity() : 5)
                .aiProcessed(false) // Default false for Tuffy processing triggers
                .build();

        if (request.getSpotifyTrackId() != null && !request.getSpotifyTrackId().trim().isEmpty()) {
            Song song = spotifyService.getOrCacheSong(request.getSpotifyTrackId().trim());
            entry.setSong(song);
        }

        DiaryEntry saved = diaryEntryRepository.save(entry);
        log.info("Diary entry ID {} successfully created for user {}", saved.getId(), author.getEmail());
        return diaryMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public DiaryEntryResponse getEntryById(UUID currentUserId, UUID entryId) {
        DiaryEntry entry = getAndValidateEntry(currentUserId, entryId);
        return diaryMapper.toResponse(entry);
    }

    @Transactional
    public DiaryEntryResponse updateEntry(UUID currentUserId, UUID entryId, DiaryEntryRequest request) {
        DiaryEntry entry = getAndValidateEntry(currentUserId, entryId);

        entry.setContent(request.getContent());
        entry.setMood(request.getMood());
        entry.setTags(diaryMapper.listToString(request.getTags()));
        entry.setFavorite(request.isFavorite());
        entry.setEntryDate(request.getEntryDate());
        if (request.getMoodIntensity() != null) {
            entry.setMoodIntensity(request.getMoodIntensity());
        }

        if (request.getSpotifyTrackId() != null && !request.getSpotifyTrackId().trim().isEmpty()) {
            Song song = spotifyService.getOrCacheSong(request.getSpotifyTrackId().trim());
            entry.setSong(song);
        } else if (request.getSpotifyTrackId() != null && request.getSpotifyTrackId().trim().isEmpty()) {
            entry.setSong(null);
        }

        DiaryEntry saved = diaryEntryRepository.save(entry);
        log.info("Diary entry ID {} successfully updated", saved.getId());
        return diaryMapper.toResponse(saved);
    }

    @Transactional
    public void deleteEntry(UUID currentUserId, UUID entryId) {
        DiaryEntry entry = getAndValidateEntry(currentUserId, entryId);
        diaryEntryRepository.delete(entry);
        log.info("Diary entry ID {} successfully deleted", entryId);
    }

    @Transactional(readOnly = true)
    public Page<DiaryEntryResponse> searchEntries(UUID currentUserId, String keyword, Pageable pageable) {
        Page<DiaryEntry> entries;
        if (keyword != null && !keyword.trim().isEmpty()) {
            entries = diaryEntryRepository.findByAuthorIdAndContentContainingIgnoreCase(currentUserId, keyword.trim(), pageable);
        } else {
            entries = diaryEntryRepository.findByAuthorId(currentUserId, pageable);
        }
        return entries.map(diaryMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<DiaryCalendarResponse> getCalendarEntries(UUID currentUserId, LocalDate start, LocalDate end) {
        List<DiaryEntry> entries = diaryEntryRepository.findByAuthorIdAndEntryDateBetween(currentUserId, start, end);
        return entries.stream()
                .map(diaryMapper::toCalendarResponse)
                .collect(Collectors.toList());
    }

    private DiaryEntry getAndValidateEntry(UUID currentUserId, UUID entryId) {
        DiaryEntry entry = diaryEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("Diary entry not found"));

        // Strict boundary: throw ResourceNotFoundException if user attempts to read another user's entry
        if (!entry.getAuthor().getId().equals(currentUserId)) {
            log.warn("Access Denied: User {} attempted to access diary entry {} owned by {}", 
                    currentUserId, entryId, entry.getAuthor().getId());
            throw new ResourceNotFoundException("Diary entry not found");
        }

        return entry;
    }
}
