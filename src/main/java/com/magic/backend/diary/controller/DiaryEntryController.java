package com.magic.backend.diary.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.diary.dto.DiaryCalendarResponse;
import com.magic.backend.diary.dto.DiaryEntryRequest;
import com.magic.backend.diary.dto.DiaryEntryResponse;
import com.magic.backend.diary.service.DiaryEntryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/diaries")
@RequiredArgsConstructor
public class DiaryEntryController {

    private final DiaryEntryService diaryEntryService;

    @PostMapping
    public ResponseEntity<ApiResponse<DiaryEntryResponse>> createEntry(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody DiaryEntryRequest request,
            HttpServletRequest servletRequest) {
        DiaryEntryResponse response = diaryEntryService.createEntry(principal.getId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Diary entry created successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DiaryEntryResponse>> getEntryById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            HttpServletRequest servletRequest) {
        DiaryEntryResponse response = diaryEntryService.getEntryById(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Diary entry retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DiaryEntryResponse>> updateEntry(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody DiaryEntryRequest request,
            HttpServletRequest servletRequest) {
        DiaryEntryResponse response = diaryEntryService.updateEntry(principal.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Diary entry updated successfully", response, servletRequest.getRequestURI()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEntry(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            HttpServletRequest servletRequest) {
        diaryEntryService.deleteEntry(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Diary entry deleted successfully", null, servletRequest.getRequestURI()));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<DiaryEntryResponse>>> searchEntries(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest servletRequest) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("entryDate").descending().and(Sort.by("createdAt").descending()));
        Page<DiaryEntryResponse> response = diaryEntryService.searchEntries(principal.getId(), keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success("Diary entries retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/calendar")
    public ResponseEntity<ApiResponse<List<DiaryCalendarResponse>>> getCalendarEntries(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            HttpServletRequest servletRequest) {
        List<DiaryCalendarResponse> response = diaryEntryService.getCalendarEntries(principal.getId(), start, end);
        return ResponseEntity.ok(ApiResponse.success("Calendar diary entries retrieved successfully", response, servletRequest.getRequestURI()));
    }
}
