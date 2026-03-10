package com.example.webapp.service;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PresenceService {

    // username -> count of sessions (multiple tabs)
    private final ConcurrentHashMap<String, Integer> onlineUsers = new ConcurrentHashMap<>();

    public void userConnected(String username) {
        if (username == null) return;
        onlineUsers.merge(username, 1, Integer::sum);
    }

    public void userDisconnected(String username) {
        if (username == null) return;
        onlineUsers.computeIfPresent(username, (k, v) -> (v <= 1) ? null : v - 1);
    }

    public Set<String> getOnlineUsers() {
        return Collections.unmodifiableSet(onlineUsers.keySet());
    }

    public boolean isOnline(String username) {
        return onlineUsers.containsKey(username);
    }
}
