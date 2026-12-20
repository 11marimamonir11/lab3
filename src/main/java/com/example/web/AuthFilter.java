package com.example.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@WebFilter("/*")
public class AuthFilter extends HttpFilter {
    private static final String LOGIN_PAGE = "/login.xhtml";

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String path = request.getServletPath();
        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }
        CurrentUser user = CurrentUser.from(request.getSession(false));
        boolean api = path.startsWith("/api");
        if (user == null) {
            if (api || path.startsWith("/ws/")) {
                JsonResponses.error(response, HttpServletResponse.SC_UNAUTHORIZED, "Login required");
            } else {
                response.sendRedirect(request.getContextPath() + LOGIN_PAGE);
            }
            return;
        }
        if ("/admin.xhtml".equals(path) && !user.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        boolean changesState = !"GET".equals(request.getMethod());
        if ((api || path.startsWith("/lab4")) && changesState && !validCsrf(request, user)) {
            JsonResponses.error(response, HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
            return;
        }
        chain.doFilter(request, response);
    }

    private static boolean isPublic(String path) {
        return LOGIN_PAGE.equals(path)
                || path.startsWith("/jakarta.faces.resource/")
                || path.startsWith("/static/")
                || "/error.html".equals(path);
    }

    private static boolean validCsrf(HttpServletRequest request, CurrentUser user) {
        String sent = request.getHeader("X-CSRF-Token");
        if (sent == null) {
            sent = request.getParameter("_csrf");
        }
        return sent != null && MessageDigest.isEqual(
                sent.getBytes(StandardCharsets.UTF_8),
                user.csrfToken().getBytes(StandardCharsets.UTF_8));
    }
}