package com.magic.backend.chat.repository;

import com.magic.backend.chat.entity.MessageReadStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface MessageReadStatusRepository extends JpaRepository<MessageReadStatus, UUID> {
    List<MessageReadStatus> findByMessageId(UUID messageId);
}
