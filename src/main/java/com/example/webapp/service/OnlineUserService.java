package com.example.webapp.service;

import java.util.Set;

public interface OnlineUserService {
    void addUser(String username);
    void removeUser(String username);
    Set<String> getOnlineUsers();
}
