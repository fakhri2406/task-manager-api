package com.portfolio.taskmanagerapi.websocket;

import java.security.Principal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketEventListener {
    private final SimpMessagingTemplate messagingTemplate;
    private final Map<String, String> onlineUsers = new ConcurrentHashMap<>();

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        SimpMessageHeaderAccessor headers = SimpMessageHeaderAccessor.wrap(event.getMessage());
        Principal user = headers.getUser();

        if (user != null) {
            String sessionId = headers.getSessionId();
            String userId = user.getName();
            onlineUsers.put(sessionId, userId);
            log.info("User connected: {} (session: {})", userId, sessionId);

            broadcastOnlineStatus(userId, true);
        }
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        SimpMessageHeaderAccessor headers = SimpMessageHeaderAccessor.wrap(event.getMessage());
        String sessionId = headers.getSessionId();

        String userId = onlineUsers.remove(sessionId);
        if (userId != null) {
            log.info("User disconnected: {} (session: {})", userId, sessionId);

            if (!onlineUsers.containsValue(userId)) {
                broadcastOnlineStatus(userId, false);
            }
        }
    }

    private void broadcastOnlineStatus(String userId, boolean online) {
        Map<String, Object> payload = Map.of(
                "userId", userId,
                "online", online
        );
        messagingTemplate.convertAndSend("/topic/presence", (Object) payload);
    }

    public boolean isUserOnline(String userId) {
        return onlineUsers.containsValue(userId);
    }
}
