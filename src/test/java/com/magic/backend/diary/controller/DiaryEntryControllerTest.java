package com.magic.backend.diary.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.diary.dto.DiaryCalendarResponse;
import com.magic.backend.diary.dto.DiaryEntryRequest;
import com.magic.backend.diary.dto.DiaryEntryResponse;
import com.magic.backend.diary.entity.Mood;
import com.magic.backend.diary.service.DiaryEntryService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DiaryEntryControllerTest {

    @Mock
    private DiaryEntryService diaryEntryService;

    @Mock
    private HttpServletRequest servletRequest;

    @InjectMocks
    private DiaryEntryController diaryEntryController;

    private UserPrincipal principal;
    private UUID userId;
    private UUID entryId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        entryId = UUID.randomUUID();
        principal = new UserPrincipal(userId, "author@example.com", "hash", Collections.emptyList(), true, Collections.emptyMap());
        when(servletRequest.getRequestURI()).thenReturn("/api/v1/diaries");
    }

    @Test
    void createEntry_Success() {
        DiaryEntryRequest request = DiaryEntryRequest.builder()
                .content("Deep thoughts")
                .mood(Mood.CALM)
                .entryDate(LocalDate.now())
                .build();

        DiaryEntryResponse mockResponse = DiaryEntryResponse.builder()
                .id(entryId)
                .authorId(userId)
                .content("Deep thoughts")
                .mood(Mood.CALM)
                .build();

        when(diaryEntryService.createEntry(eq(userId), any(DiaryEntryRequest.class))).thenReturn(mockResponse);

        ResponseEntity<ApiResponse<DiaryEntryResponse>> response = diaryEntryController.createEntry(principal, request, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Deep thoughts", response.getBody().getData().getContent());
    }

    @Test
    void getEntryById_Success() {
        DiaryEntryResponse mockResponse = DiaryEntryResponse.builder()
                .id(entryId)
                .authorId(userId)
                .content("Deep thoughts")
                .build();

        when(diaryEntryService.getEntryById(userId, entryId)).thenReturn(mockResponse);

        ResponseEntity<ApiResponse<DiaryEntryResponse>> response = diaryEntryController.getEntryById(principal, entryId, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Deep thoughts", response.getBody().getData().getContent());
    }

    @Test
    void searchEntries_Success() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("entryDate").descending().and(Sort.by("createdAt").descending()));
        Page<DiaryEntryResponse> page = new PageImpl<>(List.of(
                DiaryEntryResponse.builder().content("Deep thoughts").build()
        ));

        when(diaryEntryService.searchEntries(userId, "thoughts", pageable)).thenReturn(page);

        ResponseEntity<ApiResponse<Page<DiaryEntryResponse>>> response = diaryEntryController.searchEntries(principal, "thoughts", 0, 20, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getData().getTotalElements());
    }

    @Test
    void getCalendarEntries_Success() {
        LocalDate start = LocalDate.now().minusDays(5);
        LocalDate end = LocalDate.now().plusDays(5);

        when(diaryEntryService.getCalendarEntries(userId, start, end)).thenReturn(List.of(
                DiaryCalendarResponse.builder().mood(Mood.CALM).build()
        ));

        ResponseEntity<ApiResponse<List<DiaryCalendarResponse>>> response = diaryEntryController.getCalendarEntries(principal, start, end, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getData().size());
        assertEquals(Mood.CALM, response.getBody().getData().get(0).getMood());
    }
}
