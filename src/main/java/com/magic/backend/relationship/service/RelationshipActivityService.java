package com.magic.backend.relationship.service;

import com.magic.backend.relationship.dto.RelationshipActivityResponse;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.entity.RelationshipActivity;
import com.magic.backend.relationship.mapper.RelationshipActivityMapper;
import com.magic.backend.relationship.repository.RelationshipActivityRepository;
import com.magic.backend.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RelationshipActivityService {

    private final RelationshipActivityRepository activityRepository;
    private final RelationshipActivityMapper activityMapper;

    @Transactional
    public void logActivity(Relationship relationship, User actor, String activityType, String details) {
        RelationshipActivity activity = RelationshipActivity.builder()
                .relationship(relationship)
                .actor(actor)
                .activityType(activityType)
                .details(details)
                .build();
        
        activityRepository.save(activity);
    }

    @Transactional(readOnly = true)
    public Page<RelationshipActivityResponse> getActivityFeed(UUID relationshipId, Pageable pageable) {
        return activityRepository.findByRelationshipId(relationshipId, pageable)
                .map(activityMapper::toResponse);
    }
}
