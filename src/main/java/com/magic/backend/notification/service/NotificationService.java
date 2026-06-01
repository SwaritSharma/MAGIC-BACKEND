package com.magic.backend.notification.service;

import com.magic.backend.notification.dto.NotificationResponse;
import com.magic.backend.notification.entity.Notification;
import com.magic.backend.notification.entity.NotificationPreference;
import com.magic.backend.notification.entity.NotificationType;
import com.magic.backend.notification.mapper.NotificationMapper;
import com.magic.backend.notification.repository.NotificationPreferenceRepository;
import com.magic.backend.notification.repository.NotificationRepository;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final NotificationMapper notificationMapper;
    private final SimpMessagingTemplate messagingTemplate;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String UNREAD_COUNT_KEY_PREFIX = "notifications:unread:";

    @Transactional
    public NotificationResponse createAndSendNotification(
            User recipient,
            Relationship relationship,
            String title,
            String message,
            NotificationType type,
            UUID referenceId) {

        // Check preferences
        NotificationPreference pref = preferenceRepository.findByUserIdAndNotificationType(recipient.getId(), type)
                .orElse(null);
        if (pref != null && !pref.isEnabled()) {
            log.info("Notification of type {} is disabled for user {}", type, recipient.getId());
            return null; // Silent skip
        }

        Notification notification = Notification.builder()
                .recipient(recipient)
                .relationship(relationship)
                .title(title)
                .message(message)
                .type(type)
                .referenceId(referenceId)
                .isRead(false)
                .build();

        notification = notificationRepository.save(notification);

        // Update cache
        String cacheKey = UNREAD_COUNT_KEY_PREFIX + recipient.getId();
        redisTemplate.opsForValue().increment(cacheKey);

        NotificationResponse response = notificationMapper.toResponse(notification);

        // Push via WebSocket
        messagingTemplate.convertAndSendToUser(
                recipient.getId().toString(),
                "/queue/notifications",
                response
        );

        return response;
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotifications(UUID userId, Pageable pageable) {
        return notificationRepository.findByRecipientId(userId, pageable)
                .map(notificationMapper::toResponse);
    }

    @Transactional
    public void markAsRead(UUID notificationId, UUID userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        
        if (!notification.getRecipient().getId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        if (!notification.isRead()) {
            notification.setRead(true);
            notificationRepository.save(notification);
            
            String cacheKey = UNREAD_COUNT_KEY_PREFIX + userId;
            Long currentCount = notificationRepository.countByRecipientIdAndIsReadFalse(userId);
            redisTemplate.opsForValue().set(cacheKey, currentCount.toString());
        }
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(UUID userId) {
        String cacheKey = UNREAD_COUNT_KEY_PREFIX + userId;
        Object cachedCount = redisTemplate.opsForValue().get(cacheKey);
        
        if (cachedCount != null) {
            return Long.parseLong(cachedCount.toString());
        }

        long dbCount = notificationRepository.countByRecipientIdAndIsReadFalse(userId);
        redisTemplate.opsForValue().set(cacheKey, String.valueOf(dbCount));
        return dbCount;
    }
}
