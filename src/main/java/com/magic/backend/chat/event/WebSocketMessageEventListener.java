package com.magic.backend.chat.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketMessageEventListener {

    private final SimpMessagingTemplate messagingTemplate;

    @EventListener
    public void handleMessageSentEvent(MessageSentEvent event) {
        log.info("Received MessageSentEvent for message: {} in conversation: {}", 
                event.getMessageResponse().getId(), event.getConversationId());
        
        String destination = "/topic/conversations/" + event.getConversationId() + "/messages";
        messagingTemplate.convertAndSend(destination, event.getMessageResponse());
        
        log.info("Broadcasted message {} to destination {}", event.getMessageResponse().getId(), destination);
    }
}
