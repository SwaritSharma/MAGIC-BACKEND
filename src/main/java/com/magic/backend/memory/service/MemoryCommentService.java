package com.magic.backend.memory.service;

import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.memory.dto.MemoryCommentRequest;
import com.magic.backend.memory.dto.MemoryCommentResponse;
import com.magic.backend.memory.entity.Memory;
import com.magic.backend.memory.entity.MemoryComment;
import com.magic.backend.memory.mapper.MemoryCommentMapper;
import com.magic.backend.memory.repository.MemoryCommentRepository;
import com.magic.backend.memory.repository.MemoryRepository;
import com.magic.backend.relationship.service.RelationshipService;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemoryCommentService {

    private final MemoryCommentRepository memoryCommentRepository;
    private final MemoryRepository memoryRepository;
    private final UserRepository userRepository;
    private final RelationshipService relationshipService;
    private final MemoryCommentMapper memoryCommentMapper;

    @Transactional
    public MemoryCommentResponse addComment(UUID currentUserId, UUID memoryId, MemoryCommentRequest request) {
        Memory memory = memoryRepository.findById(memoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Memory not found"));

        relationshipService.validateMembership(currentUserId, memory.getRelationship().getId());

        User author = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        MemoryComment comment = MemoryComment.builder()
                .memory(memory)
                .author(author)
                .content(request.getContent())
                .edited(false)
                .build();

        MemoryComment saved = memoryCommentRepository.save(comment);
        log.info("Comment successfully added to Memory ID {} by user ID {}", memoryId, currentUserId);
        return memoryCommentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MemoryCommentResponse> getCommentsByMemoryId(UUID currentUserId, UUID memoryId) {
        Memory memory = memoryRepository.findById(memoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Memory not found"));

        relationshipService.validateMembership(currentUserId, memory.getRelationship().getId());

        List<MemoryComment> comments = memoryCommentRepository.findByMemoryId(memoryId);
        return comments.stream()
                .map(memoryCommentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public MemoryCommentResponse updateComment(UUID currentUserId, UUID commentId, MemoryCommentRequest request) {
        MemoryComment comment = memoryCommentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

        // Validate comment authorship
        if (!comment.getAuthor().getId().equals(currentUserId)) {
            log.warn("Unauthorized modification: User {} tried to edit comment {} owned by {}", 
                    currentUserId, commentId, comment.getAuthor().getId());
            throw new ResourceNotFoundException("Comment not found");
        }

        relationshipService.validateMembership(currentUserId, comment.getMemory().getRelationship().getId());

        comment.setContent(request.getContent());
        comment.setEdited(true);
        comment.setEditedAt(OffsetDateTime.now());

        MemoryComment saved = memoryCommentRepository.save(comment);
        log.info("Comment ID {} successfully edited by author ID {}", commentId, currentUserId);
        return memoryCommentMapper.toResponse(saved);
    }

    @Transactional
    public void deleteComment(UUID currentUserId, UUID commentId) {
        MemoryComment comment = memoryCommentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

        // Allow deletion if the user is the author of the comment or if they are in the relationship
        relationshipService.validateMembership(currentUserId, comment.getMemory().getRelationship().getId());

        if (!comment.getAuthor().getId().equals(currentUserId)) {
            log.warn("Access Warning: User {} is deleting comment {} owned by user {}", 
                    currentUserId, commentId, comment.getAuthor().getId());
        }

        memoryCommentRepository.delete(comment);
        log.info("Comment ID {} deleted successfully", commentId);
    }
}
