package com.magic.backend.diary.repository;

import com.magic.backend.diary.entity.DiaryEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DiaryEntryRepository extends JpaRepository<DiaryEntry, UUID> {

    @EntityGraph(attributePaths = {"song"})
    Optional<DiaryEntry> findById(UUID id);

    @EntityGraph(attributePaths = {"song"})

    Page<DiaryEntry> findByAuthorId(UUID authorId, Pageable pageable);

    @EntityGraph(attributePaths = {"song"})
    List<DiaryEntry> findByAuthorIdAndEntryDateBetween(UUID authorId, LocalDate startDate, LocalDate endDate);

    @EntityGraph(attributePaths = {"song"})
    Page<DiaryEntry> findByAuthorIdAndContentContainingIgnoreCase(UUID authorId, String keyword, Pageable pageable);
}
