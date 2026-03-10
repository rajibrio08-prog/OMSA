package com.example.webapp.service;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OnlineUserServiceImpl implements OnlineUserService {

    // thread-safe set
    private final Set<String> online = ConcurrentHashMap.newKeySet();

    @Override
    public void addUser(String username) {
        if (username != null) online.add(username);
    }

    @Override
    public void removeUser(String username) {
        if (username != null) online.remove(username);
    }

    @Override
    public Set<String> getOnlineUsers() {
        return Collections.unmodifiableSet(online);
    }
}
