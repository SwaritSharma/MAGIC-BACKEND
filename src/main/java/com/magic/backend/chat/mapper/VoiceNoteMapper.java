package com.magic.backend.chat.mapper;

import com.magic.backend.chat.dto.VoiceNoteResponse;
import com.magic.backend.chat.entity.VoiceNote;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VoiceNoteMapper {

    @Mapping(source = "message.id", target = "messageId")
    VoiceNoteResponse toResponse(VoiceNote voiceNote);
}
