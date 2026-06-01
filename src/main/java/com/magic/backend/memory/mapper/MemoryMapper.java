package com.magic.backend.memory.mapper;

import com.magic.backend.memory.dto.MemoryResponse;
import com.magic.backend.memory.entity.Memory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {MemoryAttachmentMapper.class, com.magic.backend.music.mapper.MusicMapper.class})
public interface MemoryMapper {

    @Mapping(source = "relationship.id", target = "relationshipId")
    @Mapping(source = "createdBy.id", target = "createdById")
    @Mapping(source = "favorite", target = "isFavorite")
    MemoryResponse toResponse(Memory memory);
}

