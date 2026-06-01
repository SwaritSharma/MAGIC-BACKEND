package com.magic.backend.relationship.repository;

import com.magic.backend.relationship.entity.RelationshipActivity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RelationshipActivityRepository extends JpaRepository<RelationshipActivity, UUID> {
    Page<RelationshipActivity> findByRelationshipId(UUID relationshipId, Pageable pageable);
}
