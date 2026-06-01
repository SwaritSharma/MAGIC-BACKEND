package com.magic.backend.chat.event;

import com.magic.backend.chat.dto.MessageResponse;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import java.util.UUID;

@Getter
public class MessageSentEvent extends ApplicationEvent {
    private final UUID conversationId;
    private final MessageResponse messageResponse;

    public MessageSentEvent(Object source, UUID conversationId, MessageResponse messageResponse) {
        super(source);
        this.conversationId = conversationId;
        this.messageResponse = messageResponse;
    }
}
