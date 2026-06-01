package com.magic.backend.chat.repository;

import com.magic.backend.chat.entity.Conversation;
import com.magic.backend.chat.entity.ConversationParticipant;
import com.magic.backend.chat.entity.Message;
import com.magic.backend.chat.entity.Reaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatRepositoryTest {

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private ConversationParticipantRepository participantRepository;

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private ReactionRepository reactionRepository;

    @Test
    void testConversationRepository_FindById() {
        UUID conversationId = UUID.randomUUID();
        Conversation conversation = new Conversation();
        conversation.setId(conversationId);

        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));

        Optional<Conversation> result = conversationRepository.findById(conversationId);
        assertTrue(result.isPresent());
        assertEquals(conversationId, result.get().getId());
    }

    @Test
    void testParticipantRepository_FindByConversationId() {
        UUID conversationId = UUID.randomUUID();
        ConversationParticipant participant = new ConversationParticipant();

        when(participantRepository.findByConversationId(conversationId)).thenReturn(List.of(participant));

        List<ConversationParticipant> result = participantRepository.findByConversationId(conversationId);
        assertEquals(1, result.size());
    }

    @Test
    void testMessageRepository_FindByConversationId() {
        UUID conversationId = UUID.randomUUID();
        Message message = new Message();
        PageRequest pageRequest = PageRequest.of(0, 10);
        Page<Message> messagePage = new PageImpl<>(List.of(message));

        when(messageRepository.findByConversationId(conversationId, pageRequest)).thenReturn(messagePage);

        Page<Message> result = messageRepository.findByConversationId(conversationId, pageRequest);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void testReactionRepository_FindByMessageId() {
        UUID messageId = UUID.randomUUID();
        Reaction reaction = new Reaction();

        when(reactionRepository.findByMessageId(messageId)).thenReturn(List.of(reaction));

        List<Reaction> result = reactionRepository.findByMessageId(messageId);
        assertEquals(1, result.size());
    }
}
