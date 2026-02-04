package com.portfolio.taskmanagerapi.service;

import com.portfolio.taskmanagerapi.entity.Task;
import com.portfolio.taskmanagerapi.entity.User;

public interface EmailService {
    void sendWelcomeEmail(User user);

    void sendTaskAssignmentEmail(User assignee, Task task);

    void sendDeadlineReminderEmail(User user, Task task);

    void sendEmail(String to, String subject, String content);
}
