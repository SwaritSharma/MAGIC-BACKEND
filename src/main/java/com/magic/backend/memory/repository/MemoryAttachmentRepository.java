package com.magic.backend.memory.repository;

import com.magic.backend.memory.entity.MemoryAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface MemoryAttachmentRepository extends JpaRepository<MemoryAttachment, UUID> {

    List<MemoryAttachment> findByMemoryId(UUID memoryId);
}
