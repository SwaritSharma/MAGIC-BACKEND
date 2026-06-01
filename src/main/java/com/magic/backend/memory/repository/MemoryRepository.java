package com.magic.backend.memory.repository;

import com.magic.backend.memory.entity.Memory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MemoryRepository extends JpaRepository<Memory, UUID> {

    @EntityGraph(attributePaths = {"song"})
    Optional<Memory> findById(UUID id);

    @EntityGraph(attributePaths = {"song"})

    Page<Memory> findByRelationshipId(UUID relationshipId, Pageable pageable);

    @Query("SELECT DISTINCT m FROM Memory m LEFT JOIN m.tags t WHERE m.relationship.id = :relationshipId " +
           "AND (:keyword IS NULL OR LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(m.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:isFavorite IS NULL OR m.isFavorite = :isFavorite) " +
           "AND (:startDate IS NULL OR m.memoryDate >= :startDate) " +
           "AND (:endDate IS NULL OR m.memoryDate <= :endDate) " +
           "AND (:tag IS NULL OR t = :tag)")
    @EntityGraph(attributePaths = {"song"})
    Page<Memory> searchMemories(
            @Param("relationshipId") UUID relationshipId,
            @Param("keyword") String keyword,
            @Param("isFavorite") Boolean isFavorite,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("tag") String tag,
            Pageable pageable);
}
