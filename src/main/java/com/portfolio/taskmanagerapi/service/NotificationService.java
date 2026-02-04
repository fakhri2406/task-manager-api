package com.portfolio.taskmanagerapi.service;

import com.portfolio.taskmanagerapi.dto.response.NotificationResponse;
import com.portfolio.taskmanagerapi.dto.response.PagedResponse;
import com.portfolio.taskmanagerapi.entity.Task;
import com.portfolio.taskmanagerapi.entity.User;
import com.portfolio.taskmanagerapi.entity.enums.NotificationType;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface NotificationService {
    PagedResponse<NotificationResponse> getNotifications(UUID userId, Pageable pageable);

    long getUnreadCount(UUID userId);

    void markAsRead(UUID notificationId, UUID userId);

    void markAllAsRead(UUID userId);

    void createNotification(User user, NotificationType type, String title, String message, String referenceId);

    void notifyTaskAssigned(Task task, User assignee);

    void notifyTaskUpdated(Task task);

    void notifyTaskCommented(Task task, User commenter);

    void notifyDeadlineApproaching(Task task);
}
