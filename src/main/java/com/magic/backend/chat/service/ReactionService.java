package com.magic.backend.chat.service;

import com.magic.backend.chat.dto.ReactionRequest;
import com.magic.backend.chat.dto.ReactionResponse;
import com.magic.backend.chat.entity.Message;
import com.magic.backend.chat.entity.Reaction;
import com.magic.backend.chat.mapper.ReactionMapper;
import com.magic.backend.chat.repository.MessageRepository;
import com.magic.backend.chat.repository.ReactionRepository;
import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReactionService {

    private final ReactionRepository reactionRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ConversationService conversationService;
    private final ReactionMapper reactionMapper;

    @Transactional
    public ReactionResponse addReaction(UUID userId, UUID messageId, ReactionRequest request) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        conversationService.validateConversationMembership(userId, message.getConversation().getId());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Reaction reaction = Reaction.builder()
                .message(message)
                .user(user)
                .reactionEmoji(request.getReactionEmoji())
                .build();

        Reaction saved = reactionRepository.save(reaction);
        log.info("Reaction '{}' added by user {} to message {}", saved.getReactionEmoji(), user.getEmail(), messageId);
        return reactionMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ReactionResponse> getReactions(UUID userId, UUID messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        conversationService.validateConversationMembership(userId, message.getConversation().getId());

        List<Reaction> reactions = reactionRepository.findByMessageId(messageId);
        return reactions.stream()
                .map(reactionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void removeReaction(UUID userId, UUID messageId, UUID reactionId) {
        Reaction reaction = reactionRepository.findById(reactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Reaction not found"));

        if (!reaction.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You are not permitted to remove this reaction.");
        }

        reactionRepository.delete(reaction);
        log.info("Reaction ID {} removed successfully", reactionId);
    }
}
