package com.magic.backend.chat.service;

import com.magic.backend.chat.dto.MessageSendRequest;
import com.magic.backend.chat.dto.MessageResponse;
import com.magic.backend.chat.entity.*;
import com.magic.backend.chat.event.MessageSentEvent;
import com.magic.backend.chat.mapper.MessageMapper;
import com.magic.backend.chat.repository.*;
import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;
    @Mock
    private MessageReadStatusRepository readStatusRepository;
    @Mock
    private ConversationParticipantRepository participantRepository;
    @Mock
    private ConversationRepository conversationRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private VoiceNoteRepository voiceNoteRepository;
    @Mock
    private MessageMapper messageMapper;
    @Mock
    private ConversationService conversationService;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private MessageService messageService;

    private UUID userId;
    private UUID conversationId;
    private User user;
    private Conversation conversation;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        conversationId = UUID.randomUUID();

        user = User.builder().email("test@example.com").build();
        user.setId(userId);

        conversation = Conversation.builder().type(ConversationType.DIRECT).build();
        conversation.setId(conversationId);
    }

    @Test
    void sendMessage_Text_Success() {
        MessageSendRequest request = MessageSendRequest.builder()
                .content("Hello World")
                .type(MessageType.TEXT)
                .build();

        Message savedMessage = Message.builder()
                .conversation(conversation)
                .sender(user)
                .content("Hello World")
                .type(MessageType.TEXT)
                .status(MessageStatus.SENT)
                .build();
        savedMessage.setId(UUID.randomUUID());

        MessageResponse mockResponse = MessageResponse.builder()
                .id(savedMessage.getId())
                .conversationId(conversationId)
                .senderId(userId)
                .content("Hello World")
                .type("TEXT")
                .status("SENT")
                .build();

        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(messageRepository.save(any(Message.class))).thenReturn(savedMessage);
        when(participantRepository.findByConversationId(conversationId)).thenReturn(Collections.emptyList());
        when(messageMapper.toResponse(any(Message.class))).thenReturn(mockResponse);

        MessageResponse result = messageService.sendMessage(userId, conversationId, request);

        assertNotNull(result);
        assertEquals("Hello World", result.getContent());
        assertEquals("TEXT", result.getType());

        verify(conversationService).validateConversationMembership(userId, conversationId);
        verify(messageRepository).save(any(Message.class));
        
        // Assert event publication
        ArgumentCaptor<MessageSentEvent> eventCaptor = ArgumentCaptor.forClass(MessageSentEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        MessageSentEvent publishedEvent = eventCaptor.getValue();
        assertEquals(conversationId, publishedEvent.getConversationId());
        assertEquals(mockResponse, publishedEvent.getMessageResponse());
    }

    @Test
    void sendMessage_Voice_Success() {
        MessageSendRequest request = MessageSendRequest.builder()
                .content("[Voice Note]")
                .type(MessageType.VOICE)
                .audioUrl("https://example.com/audio.mp3")
                .durationSeconds(12)
                .build();

        Message savedMessage = Message.builder()
                .conversation(conversation)
                .sender(user)
                .content("[Voice Note]")
                .type(MessageType.VOICE)
                .status(MessageStatus.SENT)
                .build();
        savedMessage.setId(UUID.randomUUID());

        MessageResponse mockResponse = MessageResponse.builder()
                .id(savedMessage.getId())
                .conversationId(conversationId)
                .senderId(userId)
                .content("[Voice Note]")
                .type("VOICE")
                .status("SENT")
                .build();

        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(messageRepository.save(any(Message.class))).thenReturn(savedMessage);
        when(participantRepository.findByConversationId(conversationId)).thenReturn(Collections.emptyList());
        when(messageMapper.toResponse(any(Message.class))).thenReturn(mockResponse);

        MessageResponse result = messageService.sendMessage(userId, conversationId, request);

        assertNotNull(result);
        verify(voiceNoteRepository).save(any(VoiceNote.class));
        verify(eventPublisher).publishEvent(any(MessageSentEvent.class));
    }

    @Test
    void getMessages_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Message message = Message.builder().content("Hi").sender(user).conversation(conversation).build();
        Page<Message> page = new PageImpl<>(List.of(message));

        when(messageRepository.findByConversationId(conversationId, pageable)).thenReturn(page);
        when(messageMapper.toResponse(message)).thenReturn(MessageResponse.builder().content("Hi").build());

        Page<MessageResponse> result = messageService.getMessages(userId, conversationId, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Hi", result.getContent().get(0).getContent());
        verify(conversationService).validateConversationMembership(userId, conversationId);
    }
}
