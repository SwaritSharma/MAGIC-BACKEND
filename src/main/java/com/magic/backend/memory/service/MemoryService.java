package com.magic.backend.memory.service;

import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.memory.dto.MemoryAttachmentRequest;
import com.magic.backend.memory.dto.MemoryCreateRequest;
import com.magic.backend.memory.dto.MemoryResponse;
import com.magic.backend.memory.dto.MemoryUpdateRequest;
import com.magic.backend.memory.entity.AttachmentType;
import com.magic.backend.memory.entity.Memory;
import com.magic.backend.memory.entity.MemoryAttachment;
import com.magic.backend.memory.entity.MemoryType;
import com.magic.backend.memory.mapper.MemoryMapper;
import com.magic.backend.memory.repository.MemoryRepository;
import com.magic.backend.relationship.dto.RelationshipResponse;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.repository.RelationshipRepository;
import com.magic.backend.relationship.service.RelationshipService;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemoryService {

    private final MemoryRepository memoryRepository;
    private final UserRepository userRepository;
    private final RelationshipRepository relationshipRepository;
    private final RelationshipService relationshipService;
    private final MemoryMapper memoryMapper;
    private final SpotifyService spotifyService;

    @Transactional
    public MemoryResponse createMemory(UUID currentUserId, MemoryCreateRequest request) {
        // Enforce relationship membership authorization
        relationshipService.validateMembership(currentUserId, request.getRelationshipId());

        User creator = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Relationship relationship = relationshipRepository.findById(request.getRelationshipId())
                .orElseThrow(() -> new ResourceNotFoundException("Relationship not found"));

        Memory memory = Memory.builder()
                .relationship(relationship)
                .createdBy(creator)
                .title(request.getTitle())
                .caption(request.getCaption())
                .description(request.getDescription())
                .memoryDate(request.getMemoryDate())
                .isFavorite(request.isFavorite())
                .location(request.getLocation())
                .type(request.getType() != null ? request.getType() : MemoryType.MEMORY)
                .memoryImportanceScore(request.getMemoryImportanceScore() != null ? request.getMemoryImportanceScore() : 5)
                .anniversaryReminderDate(request.getAnniversaryReminderDate())
                .tags(request.getTags() != null ? request.getTags() : new HashSet<>())
                .attachments(new ArrayList<>())
                .build();

        if (request.getSpotifyTrackId() != null && !request.getSpotifyTrackId().trim().isEmpty()) {
            Song song = spotifyService.getOrCacheSong(request.getSpotifyTrackId().trim());
            memory.setSong(song);
        }

        if (request.getAttachments() != null) {
            for (MemoryAttachmentRequest attRequest : request.getAttachments()) {
                MemoryAttachment attachment = MemoryAttachment.builder()
                        .memory(memory)
                        .s3Key(attRequest.getS3Key())
                        .contentType(attRequest.getContentType())
                        .fileSize(attRequest.getFileSize())
                        .displayOrder(attRequest.getDisplayOrder() != null ? attRequest.getDisplayOrder() : 0)
                        .type(attRequest.getType() != null ? attRequest.getType() : AttachmentType.IMAGE)
                        .build();
                memory.getAttachments().add(attachment);
            }
        }

        Memory saved = memoryRepository.save(memory);
        log.info("Memory Vault entry '{}' successfully created by user ID {} in relationship ID {}", 
                saved.getTitle(), currentUserId, relationship.getId());
        return memoryMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public MemoryResponse getMemoryById(UUID currentUserId, UUID memoryId) {
        Memory memory = memoryRepository.findById(memoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Memory not found"));

        relationshipService.validateMembership(currentUserId, memory.getRelationship().getId());
        return memoryMapper.toResponse(memory);
    }

    @Transactional
    public MemoryResponse updateMemory(UUID currentUserId, UUID memoryId, MemoryUpdateRequest request) {
        Memory memory = memoryRepository.findById(memoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Memory not found"));

        relationshipService.validateMembership(currentUserId, memory.getRelationship().getId());

        memory.setTitle(request.getTitle());
        memory.setCaption(request.getCaption());
        memory.setDescription(request.getDescription());
        memory.setMemoryDate(request.getMemoryDate());
        memory.setFavorite(request.isFavorite());
        memory.setLocation(request.getLocation());
        if (request.getType() != null) {
            memory.setType(request.getType());
        }
        if (request.getMemoryImportanceScore() != null) {
            memory.setMemoryImportanceScore(request.getMemoryImportanceScore());
        }
        memory.setAnniversaryReminderDate(request.getAnniversaryReminderDate());

        if (request.getSpotifyTrackId() != null && !request.getSpotifyTrackId().trim().isEmpty()) {
            Song song = spotifyService.getOrCacheSong(request.getSpotifyTrackId().trim());
            memory.setSong(song);
        } else if (request.getSpotifyTrackId() != null && request.getSpotifyTrackId().trim().isEmpty()) {
            memory.setSong(null); // Clear the song if explicitly passed as empty
        }

        // Update tags collection
        memory.getTags().clear();
        if (request.getTags() != null) {
            memory.getTags().addAll(request.getTags());
        }

        // Update attachments collection via JPA orphanRemoval
        memory.getAttachments().clear();
        if (request.getAttachments() != null) {
            for (MemoryAttachmentRequest attRequest : request.getAttachments()) {
                MemoryAttachment attachment = MemoryAttachment.builder()
                        .memory(memory)
                        .s3Key(attRequest.getS3Key())
                        .contentType(attRequest.getContentType())
                        .fileSize(attRequest.getFileSize())
                        .displayOrder(attRequest.getDisplayOrder() != null ? attRequest.getDisplayOrder() : 0)
                        .type(attRequest.getType() != null ? attRequest.getType() : AttachmentType.IMAGE)
                        .build();
                memory.getAttachments().add(attachment);
            }
        }

        Memory saved = memoryRepository.save(memory);
        log.info("Memory Vault entry ID {} updated successfully", memoryId);
        return memoryMapper.toResponse(saved);
    }

    @Transactional
    public void deleteMemory(UUID currentUserId, UUID memoryId) {
        Memory memory = memoryRepository.findById(memoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Memory not found"));

        relationshipService.validateMembership(currentUserId, memory.getRelationship().getId());
        memoryRepository.delete(memory);
        log.info("Memory Vault entry ID {} deleted successfully", memoryId);
    }

    @Transactional
    public MemoryResponse toggleFavorite(UUID currentUserId, UUID memoryId) {
        Memory memory = memoryRepository.findById(memoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Memory not found"));

        relationshipService.validateMembership(currentUserId, memory.getRelationship().getId());
        memory.setFavorite(!memory.isFavorite());
        Memory saved = memoryRepository.save(memory);
        log.info("Memory Vault entry ID {} favorite toggled to {}", memoryId, saved.isFavorite());
        return memoryMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<MemoryResponse> searchMemories(
            UUID currentUserId,
            UUID relationshipId,
            String keyword,
            Boolean isFavorite,
            LocalDate startDate,
            LocalDate endDate,
            String tag,
            Pageable pageable) {

        if (relationshipId == null) {
            RelationshipResponse activeRel = relationshipService.getCurrentRelationship(currentUserId);
            relationshipId = activeRel.getId();
        } else {
            relationshipService.validateMembership(currentUserId, relationshipId);
        }

        Page<Memory> searchResults = memoryRepository.searchMemories(
                relationshipId,
                keyword != null && !keyword.trim().isEmpty() ? keyword.trim() : null,
                isFavorite,
                startDate,
                endDate,
                tag != null && !tag.trim().isEmpty() ? tag.trim() : null,
                pageable
        );

        return searchResults.map(memoryMapper::toResponse);
    }
}
