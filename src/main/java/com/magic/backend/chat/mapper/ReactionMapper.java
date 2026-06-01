package com.magic.backend.chat.mapper;

import com.magic.backend.chat.dto.ReactionResponse;
import com.magic.backend.chat.entity.Reaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReactionMapper {

    @Mapping(source = "message.id", target = "messageId")
    @Mapping(source = "user.id", target = "userId")
    ReactionResponse toResponse(Reaction reaction);
}
