package com.magic.backend.chat.service;

import com.magic.backend.chat.dto.VoiceNoteResponse;
import com.magic.backend.chat.entity.Message;
import com.magic.backend.chat.entity.VoiceNote;
import com.magic.backend.chat.mapper.VoiceNoteMapper;
import com.magic.backend.chat.repository.MessageRepository;
import com.magic.backend.chat.repository.VoiceNoteRepository;
import com.magic.backend.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VoiceNoteService {

    private final VoiceNoteRepository voiceNoteRepository;
    private final MessageRepository messageRepository;
    private final ConversationService conversationService;
    private final VoiceNoteMapper voiceNoteMapper;

    @Transactional(readOnly = true)
    public VoiceNoteResponse getVoiceNote(UUID userId, UUID messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        conversationService.validateConversationMembership(userId, message.getConversation().getId());

        VoiceNote voiceNote = voiceNoteRepository.findByMessageId(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Voice note not found for message: " + messageId));

        return voiceNoteMapper.toResponse(voiceNote);
    }

    @Transactional
    public VoiceNoteResponse updateVoiceNoteTranscription(UUID userId, UUID messageId, String transcription) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        conversationService.validateConversationMembership(userId, message.getConversation().getId());

        VoiceNote voiceNote = voiceNoteRepository.findByMessageId(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Voice note not found for message: " + messageId));

        voiceNote.setTranscription(transcription);
        VoiceNote saved = voiceNoteRepository.save(voiceNote);
        log.info("Transcription updated for voice note ID {}", saved.getId());
        return voiceNoteMapper.toResponse(saved);
    }
}
