package com.portfolio.taskmanagerapi.websocket;

import com.portfolio.taskmanagerapi.dto.response.NotificationResponse;
import com.portfolio.taskmanagerapi.dto.response.TaskResponse;

import java.util.UUID;

public interface WebSocketService {

    void sendNotificationToUser(String userId, NotificationResponse notification);

    void sendTaskUpdateToProject(UUID projectId, TaskResponse task);

    void broadcastToProject(UUID projectId, String eventType, Object payload);
}
