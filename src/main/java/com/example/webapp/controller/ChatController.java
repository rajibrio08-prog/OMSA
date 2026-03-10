package com.example.webapp.controller;

import com.example.webapp.dto.ChatMessageDto;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {

    private final SimpMessagingTemplate template;

    public ChatController(SimpMessagingTemplate template) {
        this.template = template;
    }

    @MessageMapping("/chat.send")
    public void sendMessage(ChatMessageDto dto) {

        // PUBLIC CHAT (no receiver)
        if (dto.getReceiver() == null || dto.getReceiver().isBlank()) {
            template.convertAndSend("/topic/public", dto);
            return;
        }

        // PRIVATE CHAT — send only to receiver
        String receiverTopic = "/topic/user." + dto.getReceiver();
        template.convertAndSend(receiverTopic, dto);

        // Echo back to sender so sender UI updates
        String senderTopic = "/topic/user." + dto.getSender();
        template.convertAndSend(senderTopic, dto);
    }
}
