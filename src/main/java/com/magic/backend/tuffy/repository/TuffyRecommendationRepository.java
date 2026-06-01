package com.magic.backend.tuffy.repository;

import com.magic.backend.tuffy.entity.TuffyRecommendation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TuffyRecommendationRepository extends JpaRepository<TuffyRecommendation, UUID> {
    Page<TuffyRecommendation> findByRelationshipIdAndUserIdAndIsDismissedFalseAndIsCompletedFalse(UUID relationshipId, UUID userId, Pageable pageable);
    List<TuffyRecommendation> findByRelationshipIdAndUserIdAndIsDismissedFalseAndIsCompletedFalse(UUID relationshipId, UUID userId);
}
