package com.example.web;

import com.example.model.Role;
import jakarta.servlet.http.HttpSession;

import java.io.Serializable;

public record CurrentUser(long id, String username, Role role, String csrfToken) implements Serializable {
    public static final String SESSION_KEY = "currentUser";

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public static CurrentUser from(HttpSession session) {
        return session == null ? null : (CurrentUser) session.getAttribute(SESSION_KEY);
    }
}
