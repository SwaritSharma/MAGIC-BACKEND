package com.magic.backend.chat.mapper;

import com.magic.backend.chat.dto.ConversationResponse;
import com.magic.backend.chat.entity.Conversation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ConversationMapper {

    @Mapping(source = "relationship.id", target = "relationshipId")
    ConversationResponse toResponse(Conversation conversation);
}
