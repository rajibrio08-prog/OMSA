package com.example.webapp.config;

import com.example.webapp.service.OnlineUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
public class PresenceEventListener {

    private final Logger log = LoggerFactory.getLogger(getClass());
    private final SimpMessagingTemplate template;
    private final OnlineUserService onlineUserService;

    public PresenceEventListener(SimpMessagingTemplate template,
                                 OnlineUserService onlineUserService) {
        this.template = template;
        this.onlineUserService = onlineUserService;
    }

    /** 1️⃣ STOMP CONNECT */
    @EventListener
    public void handleSessionConnect(SessionConnectEvent event) {

        StompHeaderAccessor sha = StompHeaderAccessor.wrap(event.getMessage());

        // ALWAYS read from WebSocket session attributes
        String username = (String) sha.getSessionAttributes().get("username");

        if (username == null || username.isBlank()) {
            username = "anonymous";
        }

        log.info("SessionConnect → username: {}", username);

        onlineUserService.addUser(username);
        template.convertAndSend("/topic/onlineUsers", onlineUserService.getOnlineUsers());
    }

    /** 2️⃣ Just for debugging */
    @EventListener
    public void handleSessionConnected(SessionConnectedEvent event) {
        StompHeaderAccessor sha = StompHeaderAccessor.wrap(event.getMessage());
        log.info("SessionConnected → sessionId: {}", sha.getSessionId());
    }

    /** 3️⃣ STOMP DISCONNECT */
    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {

        StompHeaderAccessor sha = StompHeaderAccessor.wrap(event.getMessage());

        String username = (String) sha.getSessionAttributes().get("username");

        if (username == null || username.isBlank()) {
            username = "anonymous";
        }

        log.info("SessionDisconnect → username: {}", username);

        onlineUserService.removeUser(username);
        template.convertAndSend("/topic/onlineUsers", onlineUserService.getOnlineUsers());
    }
}
