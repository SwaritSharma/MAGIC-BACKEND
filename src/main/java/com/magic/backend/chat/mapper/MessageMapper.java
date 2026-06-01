package com.magic.backend.chat.mapper;

import com.magic.backend.chat.dto.MessageResponse;
import com.magic.backend.chat.entity.Message;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MessageMapper {

    @Mapping(source = "conversation.id", target = "conversationId")
    @Mapping(source = "sender.id", target = "senderId")
    MessageResponse toResponse(Message message);
}
