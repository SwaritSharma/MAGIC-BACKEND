package com.magic.backend.memory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoryCommentRequest {

    @NotBlank(message = "Comment content is required")
    private String content;
}
