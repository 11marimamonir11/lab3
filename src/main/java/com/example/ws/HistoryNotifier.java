package com.example.ws;

import com.example.service.HistoryChanged;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.websocket.Session;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class HistoryNotifier {
    private final Map<Long, Set<Session>> sessions = new ConcurrentHashMap<>();

    void add(long userId, Session session) {
        sessions.computeIfAbsent(userId, id -> ConcurrentHashMap.newKeySet()).add(session);
    }

    void remove(long userId, Session session) {
        Set<Session> set = sessions.get(userId);
        if (set != null) {
            set.remove(session);
        }
    }

    void onHistoryChanged(@Observes(during = TransactionPhase.AFTER_SUCCESS) HistoryChanged event) {
        for (Session session : sessions.getOrDefault(event.userId(), Set.of())) {
            if (session.isOpen()) {
                session.getAsyncRemote().sendText("history-changed");
            }
        }
    }
}
