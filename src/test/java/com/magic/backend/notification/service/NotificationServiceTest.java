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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationPreferenceRepository preferenceRepository;

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private NotificationService notificationService;

    private User recipient;
    private Relationship relationship;
    private UUID referenceId;

    @BeforeEach
    void setUp() {
        recipient = new User();
        recipient.setId(UUID.randomUUID());
        relationship = new Relationship();
        relationship.setId(UUID.randomUUID());
        referenceId = UUID.randomUUID();
        
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void createAndSendNotification_ShouldSend_WhenPreferenceAllows() {
        Notification notification = Notification.builder().id(UUID.randomUUID()).recipient(recipient).build();
        NotificationResponse response = NotificationResponse.builder().id(notification.getId()).build();

        when(preferenceRepository.findByUserIdAndNotificationType(recipient.getId(), NotificationType.SYSTEM))
                .thenReturn(Optional.empty());
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);
        when(notificationMapper.toResponse(notification)).thenReturn(response);

        NotificationResponse result = notificationService.createAndSendNotification(
                recipient, relationship, "Title", "Message", NotificationType.SYSTEM, referenceId);

        assertNotNull(result);
        assertEquals(response.getId(), result.getId());
        verify(valueOperations).increment("notifications:unread:" + recipient.getId());
        verify(messagingTemplate).convertAndSendToUser(recipient.getId().toString(), "/queue/notifications", response);
    }

    @Test
    void createAndSendNotification_ShouldNotSend_WhenPreferenceDisabled() {
        NotificationPreference pref = NotificationPreference.builder().isEnabled(false).build();
        when(preferenceRepository.findByUserIdAndNotificationType(recipient.getId(), NotificationType.SYSTEM))
                .thenReturn(Optional.of(pref));

        NotificationResponse result = notificationService.createAndSendNotification(
                recipient, relationship, "Title", "Message", NotificationType.SYSTEM, referenceId);

        assertNull(result);
        verify(notificationRepository, never()).save(any());
        verify(messagingTemplate, never()).convertAndSendToUser(anyString(), anyString(), any());
    }

    @Test
    void markAsRead_ShouldUpdateReadStatus_WhenNotRead() {
        UUID notificationId = UUID.randomUUID();
        Notification notification = Notification.builder()
                .id(notificationId)
                .recipient(recipient)
                .isRead(false)
                .build();

        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(notification));
        when(notificationRepository.countByRecipientIdAndIsReadFalse(recipient.getId())).thenReturn(5L);

        notificationService.markAsRead(notificationId, recipient.getId());

        assertTrue(notification.isRead());
        verify(notificationRepository).save(notification);
        verify(valueOperations).set("notifications:unread:" + recipient.getId(), "5");
    }

    @Test
    void getUnreadCount_ShouldReturnFromCache_WhenCached() {
        when(valueOperations.get("notifications:unread:" + recipient.getId())).thenReturn("10");

        long count = notificationService.getUnreadCount(recipient.getId());

        assertEquals(10L, count);
        verify(notificationRepository, never()).countByRecipientIdAndIsReadFalse(any());
    }

    @Test
    void getUnreadCount_ShouldReturnFromDB_WhenNotCached() {
        when(valueOperations.get("notifications:unread:" + recipient.getId())).thenReturn(null);
        when(notificationRepository.countByRecipientIdAndIsReadFalse(recipient.getId())).thenReturn(7L);

        long count = notificationService.getUnreadCount(recipient.getId());

        assertEquals(7L, count);
        verify(valueOperations).set("notifications:unread:" + recipient.getId(), "7");
    }
}
