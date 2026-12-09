package com.example.ws;

import jakarta.inject.Inject;
import jakarta.websocket.CloseReason;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;

@ServerEndpoint(value = "/ws/history", configurator = HttpSessionConfigurator.class)
public class HistoryEndpoint {

    private static final System.Logger LOG = System.getLogger(HistoryEndpoint.class.getName());

    @Inject
    private HistoryNotifier notifier;

    private Long userId;

    @OnOpen
    public void open(Session session, EndpointConfig config) throws IOException {
        userId = (Long) config.getUserProperties().get(HttpSessionConfigurator.USER_ID);
        if (userId == null) {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Login required"));
            return;
        }
        notifier.add(userId, session);
        session.getBasicRemote().sendText("connected");
    }

    @OnClose
    public void close(Session session) {
        if (userId != null) {
            notifier.remove(userId, session);
        }
    }

    @OnError
    public void error(Session session, Throwable error) {
        LOG.log(System.Logger.Level.DEBUG, "WebSocket error", error);
        close(session);
    }
}
