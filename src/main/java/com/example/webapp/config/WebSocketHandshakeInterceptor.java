package com.example.webapp.config;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Component
public class WebSocketHandshakeInterceptor implements HandshakeInterceptor {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Override
    public boolean beforeHandshake(ServerHttpRequest request,
                                   ServerHttpResponse response,
                                   WebSocketHandler wsHandler,
                                   Map<String, Object> attributes) {

        try {
            if (request instanceof ServletServerHttpRequest servletReq) {

                HttpServletRequest httpReq = servletReq.getServletRequest();

                String username = null;

                // 1️⃣ Read from session
                Object nameObj = httpReq.getSession(false) != null ?
                        httpReq.getSession(false).getAttribute("empName") : null;

                if (nameObj != null) username = String.valueOf(nameObj);

                log.info("Handshake → session empName = {}", nameObj);

                // 2️⃣ If still null, read query param
                if (username == null || username.isBlank()) {
                    username = httpReq.getParameter("username");
                }

                // 3️⃣ If still null, read header
                if (username == null || username.isBlank()) {
                    username = request.getHeaders().getFirst("username");
                }

                // 4️⃣ Final fallback
                if (username == null || username.isBlank()) {
                    username = "anonymous";
                }

                attributes.put("username", username);

                log.info("Handshake accepted → username = {}", username);
            }
        } catch (Exception e) {
            log.error("Handshake error:", e);
        }

        return true;
    }


    @Override
    public void afterHandshake(ServerHttpRequest request,
                               ServerHttpResponse response,
                               WebSocketHandler wsHandler,
                               Exception exception) {
        // no-op
    }
}
