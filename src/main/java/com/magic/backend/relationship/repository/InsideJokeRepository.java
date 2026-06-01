package com.magic.backend.relationship.repository;

import com.magic.backend.relationship.entity.InsideJoke;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface InsideJokeRepository extends JpaRepository<InsideJoke, UUID> {
    List<InsideJoke> findByRelationshipId(UUID relationshipId);
}
