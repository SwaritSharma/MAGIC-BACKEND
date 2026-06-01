package com.magic.backend.tuffy.repository;

import com.magic.backend.tuffy.entity.TuffyFact;
import com.magic.backend.tuffy.entity.TuffyFactType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TuffyFactRepository extends JpaRepository<TuffyFact, UUID> {
    List<TuffyFact> findByRelationshipId(UUID relationshipId);
    Page<TuffyFact> findByRelationshipId(UUID relationshipId, Pageable pageable);
    List<TuffyFact> findByRelationshipIdAndFactType(UUID relationshipId, TuffyFactType factType);
    List<TuffyFact> findByRelationshipIdAndUserId(UUID relationshipId, UUID userId);
}
