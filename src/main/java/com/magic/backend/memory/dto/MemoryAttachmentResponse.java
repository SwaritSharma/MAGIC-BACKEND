package com.magic.backend.memory.dto;

import com.magic.backend.memory.entity.AttachmentType;
import lombok.*;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoryAttachmentResponse {
    private UUID id;
    private String s3Key;
    private String contentType;
    private Long fileSize;
    private Integer displayOrder;
    private AttachmentType type;
}
