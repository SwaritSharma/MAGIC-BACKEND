package com.magic.backend.tuffy.repository;

import com.magic.backend.tuffy.entity.TuffyMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TuffyMessageRepository extends JpaRepository<TuffyMessage, UUID> {
    Page<TuffyMessage> findBySessionId(UUID sessionId, Pageable pageable);
    List<TuffyMessage> findBySessionIdOrderByCreatedAtAsc(UUID sessionId);
}
