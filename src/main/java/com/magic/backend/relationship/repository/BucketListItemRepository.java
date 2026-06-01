package com.magic.backend.relationship.repository;

import com.magic.backend.relationship.entity.BucketListItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface BucketListItemRepository extends JpaRepository<BucketListItem, UUID> {
    List<BucketListItem> findByRelationshipId(UUID relationshipId);
}
