package com.magic.backend.memory.dto;

import com.magic.backend.memory.entity.AttachmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoryAttachmentRequest {

    @NotBlank(message = "S3 Key is required")
    private String s3Key;

    @NotBlank(message = "Content Type is required")
    private String contentType;

    @NotNull(message = "File Size is required")
    private Long fileSize;

    private Integer displayOrder;

    private AttachmentType type;
}
