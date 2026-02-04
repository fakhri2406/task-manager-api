package com.portfolio.taskmanagerapi.service.impl;

import com.portfolio.taskmanagerapi.dto.response.NotificationResponse;
import com.portfolio.taskmanagerapi.dto.response.PagedResponse;
import com.portfolio.taskmanagerapi.entity.Notification;
import com.portfolio.taskmanagerapi.entity.Task;
import com.portfolio.taskmanagerapi.entity.User;
import com.portfolio.taskmanagerapi.entity.enums.NotificationType;
import com.portfolio.taskmanagerapi.mapper.NotificationMapper;
import com.portfolio.taskmanagerapi.repository.NotificationRepository;
import com.portfolio.taskmanagerapi.service.NotificationService;
import com.portfolio.taskmanagerapi.websocket.WebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final WebSocketService webSocketService;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<NotificationResponse> getNotifications(UUID userId, Pageable pageable) {
        Page<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        List<NotificationResponse> notificationResponses = notifications.getContent().stream()
                .map(notificationMapper::toResponse)
                .collect(Collectors.toList());
        return PagedResponse.of(notifications, notificationResponses);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(UUID userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }

    @Override
    @Transactional
    public void markAsRead(UUID notificationId, UUID userId) {
        notificationRepository.markAsRead(notificationId);
    }

    @Override
    @Transactional
    public void markAllAsRead(UUID userId) {
        notificationRepository.markAllAsReadByUserId(userId);
    }

    @Override
    @Transactional
    public void createNotification(User user, NotificationType type, String title, String message, String referenceId) {
        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .title(title)
                .message(message)
                .referenceId(referenceId)
                .read(false)
                .build();

        notification = notificationRepository.save(notification);
        NotificationResponse response = notificationMapper.toResponse(notification);

        webSocketService.sendNotificationToUser(user.getId().toString(), response);
    }

    @Override
    @Transactional
    public void notifyTaskAssigned(Task task, User assignee) {
        String title = "Task Assigned";
        String message = String.format("You have been assigned to task: %s", task.getTitle());
        createNotification(assignee, NotificationType.TASK_ASSIGNED, title, message, task.getId().toString());
    }

    @Override
    @Transactional
    public void notifyTaskUpdated(Task task) {
        if (task.getAssignee() != null && !task.getAssignee().getId().equals(task.getCreatedBy().getId())) {
            String title = "Task Updated";
            String message = String.format("Task '%s' has been updated", task.getTitle());
            createNotification(task.getAssignee(), NotificationType.TASK_UPDATED, title, message, task.getId().toString());
        }
    }

    @Override
    @Transactional
    public void notifyTaskCommented(Task task, User commenter) {
        if (task.getAssignee() != null && !task.getAssignee().getId().equals(commenter.getId())) {
            String title = "New Comment";
            String message = String.format("%s commented on task: %s", commenter.getFullName(), task.getTitle());
            createNotification(task.getAssignee(), NotificationType.TASK_COMMENTED, title, message, task.getId().toString());
        }

        if (!task.getCreatedBy().getId().equals(commenter.getId()) &&
                (task.getAssignee() == null || !task.getCreatedBy().getId().equals(task.getAssignee().getId()))) {
            String title = "New Comment";
            String message = String.format("%s commented on task: %s", commenter.getFullName(), task.getTitle());
            createNotification(task.getCreatedBy(), NotificationType.TASK_COMMENTED, title, message, task.getId().toString());
        }
    }

    @Override
    @Transactional
    public void notifyDeadlineApproaching(Task task) {
        if (task.getAssignee() != null) {
            String title = "Deadline Approaching";
            String message = String.format("Task '%s' is due on %s", task.getTitle(), task.getDueDate());
            createNotification(task.getAssignee(), NotificationType.DEADLINE_APPROACHING, title, message, task.getId().toString());
        }
    }
}
