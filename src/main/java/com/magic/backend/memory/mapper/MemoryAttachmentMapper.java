package com.magic.backend.memory.mapper;

import com.magic.backend.memory.dto.MemoryAttachmentResponse;
import com.magic.backend.memory.entity.MemoryAttachment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MemoryAttachmentMapper {

    MemoryAttachmentResponse toResponse(MemoryAttachment attachment);
}
