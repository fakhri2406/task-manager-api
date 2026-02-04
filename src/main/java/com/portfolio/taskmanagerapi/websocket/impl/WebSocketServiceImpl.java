package com.portfolio.taskmanagerapi.websocket.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.portfolio.taskmanagerapi.dto.response.NotificationResponse;
import com.portfolio.taskmanagerapi.dto.response.TaskResponse;
import com.portfolio.taskmanagerapi.websocket.WebSocketService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketServiceImpl implements WebSocketService {
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void sendNotificationToUser(String userId, NotificationResponse notification) {
        log.debug("Sending notification to user: {}", userId);
        messagingTemplate.convertAndSendToUser(userId, "/queue/notifications", notification);
    }

    @Override
    public void sendTaskUpdateToProject(UUID projectId, TaskResponse task) {
        log.debug("Sending task update to project: {}", projectId);
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "TASK_UPDATED");
        payload.put("data", task);
        String destination = "/topic/project/" + projectId;
        messagingTemplate.convertAndSend(destination, (Object) payload);
    }

    @Override
    public void broadcastToProject(UUID projectId, String eventType, Object payload) {
        log.debug("Broadcasting {} to project: {}", eventType, projectId);
        Map<String, Object> message = new HashMap<>();
        message.put("type", eventType);
        message.put("data", payload);
        String destination = "/topic/project/" + projectId;
        messagingTemplate.convertAndSend(destination, (Object) message);
    }
}
