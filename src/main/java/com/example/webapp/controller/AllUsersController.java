package com.example.webapp.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
public class AllUsersController {

    // Simple in-memory online list
    private static final Set<String> onlineUsers = new HashSet<>();

    @GetMapping("/all-users")
    public List<Map<String, String>> getAllUsers(HttpSession session) {

        String current = (String) session.getAttribute("empName");

        if (current != null && !current.isBlank()) {
            onlineUsers.add(current);
        }

        List<Map<String, String>> list = new ArrayList<>();

        for (String u : onlineUsers) {
            Map<String, String> map = new HashMap<>();
            map.put("username", u);
            map.put("status", "online");
            list.add(map);
        }

        return list;
    }
}
