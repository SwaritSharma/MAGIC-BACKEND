package com.magic.backend.memory.mapper;

import com.magic.backend.memory.dto.MemoryCommentResponse;
import com.magic.backend.memory.entity.MemoryComment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MemoryCommentMapper {

    @Mapping(source = "memory.id", target = "memoryId")
    @Mapping(source = "author.id", target = "authorId")
    MemoryCommentResponse toResponse(MemoryComment comment);
}
