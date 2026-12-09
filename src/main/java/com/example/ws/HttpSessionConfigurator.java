package com.example.ws;

import com.example.web.CurrentUser;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;

import java.net.URI;
import java.util.List;

public class HttpSessionConfigurator extends ServerEndpointConfig.Configurator {
    static final String USER_ID = "userId";

    @Override
    public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest request, HandshakeResponse response) {
        config.getUserProperties().remove(USER_ID);
        CurrentUser user = CurrentUser.from((HttpSession) request.getHttpSession());
        if (user != null && sameOrigin(request)) {
            config.getUserProperties().put(USER_ID, user.id());
        }
    }

    private static boolean sameOrigin(HandshakeRequest request) {
        List<String> origin = request.getHeaders().get("Origin");
        List<String> host = request.getHeaders().get("Host");
        if (origin == null || host == null || origin.isEmpty() || host.isEmpty()) {
            return false;
        }
        try {
            return host.getFirst().equals(URI.create(origin.getFirst()).getAuthority());
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
