package com.magic.backend.memory.repository;

import com.magic.backend.memory.entity.MemoryComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface MemoryCommentRepository extends JpaRepository<MemoryComment, UUID> {

    List<MemoryComment> findByMemoryId(UUID memoryId);
}
