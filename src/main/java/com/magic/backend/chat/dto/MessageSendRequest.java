package com.magic.backend.chat.dto;

import com.magic.backend.chat.entity.MessageType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageSendRequest {

    private String content;

    @Builder.Default
    private MessageType type = MessageType.TEXT;

    // Optional voice note properties
    private String audioUrl;
    private Integer durationSeconds;
}
