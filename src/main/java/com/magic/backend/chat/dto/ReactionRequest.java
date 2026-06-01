package com.magic.backend.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReactionRequest {

    @NotBlank(message = "Emoji is required")
    @Size(max = 10, message = "Emoji representation is too long")
    private String reactionEmoji;
}
