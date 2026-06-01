package com.magic.backend.chat.service;

import com.magic.backend.chat.dto.MessageSendRequest;
import com.magic.backend.chat.dto.MessageResponse;
import com.magic.backend.chat.entity.*;
import com.magic.backend.chat.mapper.MessageMapper;
import com.magic.backend.chat.repository.*;
import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository messageRepository;
    private final MessageReadStatusRepository readStatusRepository;
    private final ConversationParticipantRepository participantRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final VoiceNoteRepository voiceNoteRepository;
    private final MessageMapper messageMapper;
    private final ConversationService conversationService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public MessageResponse sendMessage(UUID senderId, UUID conversationId, MessageSendRequest request) {
        // Enforce conversation participant membership
        conversationService.validateConversationMembership(senderId, conversationId);

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender user not found"));

        // Create Message
        Message message = Message.builder()
                .conversation(conversation)
                .sender(sender)
                .content(request.getContent())
                .type(request.getType())
                .status(MessageStatus.SENT)
                .build();
        Message saved = messageRepository.save(message);

        // If VOICE message, populate VoiceNote child
        if (request.getType() == MessageType.VOICE && request.getAudioUrl() != null) {
            VoiceNote voiceNote = VoiceNote.builder()
                    .message(saved)
                    .audioUrl(request.getAudioUrl())
                    .durationSeconds(request.getDurationSeconds())
                    .build();
            voiceNoteRepository.save(voiceNote);
        }

        // Initialize read status for other participants
        List<ConversationParticipant> participants = participantRepository.findByConversationId(conversationId);
        for (ConversationParticipant p : participants) {
            if (!p.getUser().getId().equals(senderId)) {
                MessageReadStatus readStatus = MessageReadStatus.builder()
                        .message(saved)
                        .user(p.getUser())
                        .build();
                readStatusRepository.save(readStatus);
            }
        }

        log.info("Message sent in conversation ID {} by user {}", conversationId, sender.getEmail());
        MessageResponse response = messageMapper.toResponse(saved);
        eventPublisher.publishEvent(new com.magic.backend.chat.event.MessageSentEvent(this, conversationId, response));
        return response;
    }

    @Transactional(readOnly = true)
    public Page<MessageResponse> getMessages(UUID currentUserId, UUID conversationId, Pageable pageable) {
        conversationService.validateConversationMembership(currentUserId, conversationId);
        Page<Message> messages = messageRepository.findByConversationId(conversationId, pageable);
        return messages.map(messageMapper::toResponse);
    }

    @Transactional
    public void markAsRead(UUID currentUserId, UUID messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        // Enforce conversation membership
        conversationService.validateConversationMembership(currentUserId, message.getConversation().getId());

        List<MessageReadStatus> statuses = readStatusRepository.findByMessageId(messageId);
        for (MessageReadStatus status : statuses) {
            if (status.getUser().getId().equals(currentUserId) && status.getReadAt() == null) {
                status.setReadAt(OffsetDateTime.now());
                readStatusRepository.save(status);
            }
        }

        // Check if all statuses have been read, then update message status to SEEN
        boolean allSeen = readStatusRepository.findByMessageId(messageId).stream()
                .allMatch(s -> s.getReadAt() != null);
        if (allSeen && message.getStatus() != MessageStatus.SEEN) {
            message.setStatus(MessageStatus.SEEN);
            messageRepository.save(message);
        }
    }
}
