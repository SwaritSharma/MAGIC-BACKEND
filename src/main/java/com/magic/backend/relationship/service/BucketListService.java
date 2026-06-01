package com.magic.backend.relationship.service;

import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.relationship.dto.BucketListItemRequest;
import com.magic.backend.relationship.dto.BucketListItemResponse;
import com.magic.backend.relationship.dto.RelationshipResponse;
import com.magic.backend.relationship.entity.BucketListItem;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.mapper.BucketListMapper;
import com.magic.backend.relationship.repository.BucketListItemRepository;
import com.magic.backend.relationship.repository.RelationshipRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BucketListService {

    private final BucketListItemRepository bucketListItemRepository;
    private final RelationshipRepository relationshipRepository;
    private final RelationshipService relationshipService;
    private final BucketListMapper bucketListMapper;

    @Transactional
    public BucketListItemResponse createItem(UUID currentUserId, BucketListItemRequest request) {
        RelationshipResponse activeRel = relationshipService.getCurrentRelationship(currentUserId);
        Relationship relationship = relationshipRepository.findById(activeRel.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Active relationship not found"));

        BucketListItem item = BucketListItem.builder()
                .relationship(relationship)
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus())
                .targetDate(request.getTargetDate())
                .build();

        BucketListItem saved = bucketListItemRepository.save(item);
        log.info("Bucket list item '{}' created for relationship ID {}", saved.getTitle(), activeRel.getId());
        return bucketListMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BucketListItemResponse> getItems(UUID currentUserId) {
        RelationshipResponse activeRel = relationshipService.getCurrentRelationship(currentUserId);
        
        List<BucketListItem> items = bucketListItemRepository
                .findByRelationshipId(activeRel.getId());

        return items.stream()
                .map(bucketListMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BucketListItemResponse getItem(UUID currentUserId, UUID itemId) {
        BucketListItem item = bucketListItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Bucket list item not found: " + itemId));

        relationshipService.validateMembership(currentUserId, item.getRelationship().getId());
        return bucketListMapper.toResponse(item);
    }

    @Transactional
    public BucketListItemResponse updateItem(UUID currentUserId, UUID itemId, BucketListItemRequest request) {
        BucketListItem item = bucketListItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Bucket list item not found: " + itemId));

        relationshipService.validateMembership(currentUserId, item.getRelationship().getId());

        bucketListMapper.updateEntityFromDto(request, item);
        BucketListItem saved = bucketListItemRepository.save(item);
        log.info("Bucket list item ID {} updated: '{}'", itemId, saved.getTitle());
        return bucketListMapper.toResponse(saved);
    }

    @Transactional
    public void deleteItem(UUID currentUserId, UUID itemId) {
        BucketListItem item = bucketListItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Bucket list item not found: " + itemId));

        relationshipService.validateMembership(currentUserId, item.getRelationship().getId());

        bucketListItemRepository.delete(item);
        log.info("Bucket list item ID {} deleted successfully", itemId);
    }
}
