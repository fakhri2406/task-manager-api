package com.portfolio.taskmanagerapi.scheduler;

import com.portfolio.taskmanagerapi.entity.Task;
import com.portfolio.taskmanagerapi.repository.RefreshTokenRepository;
import com.portfolio.taskmanagerapi.repository.TaskRepository;
import com.portfolio.taskmanagerapi.service.EmailService;
import com.portfolio.taskmanagerapi.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledTasks {
    private final TaskRepository taskRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    @Scheduled(cron = "0 0 9 * * *")
    @Transactional
    public void sendDeadlineReminders() {
        log.info("Running deadline reminder job");
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Task> tasks = taskRepository.findTasksWithDeadlineOn(tomorrow);

        for (Task task : tasks) {
            if (task.getAssignee() != null) {
                notificationService.notifyDeadlineApproaching(task);
                emailService.sendDeadlineReminderEmail(task.getAssignee(), task);
            }
        }

        log.info("Sent deadline reminders for {} tasks", tasks.size());
    }

    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanupExpiredTokens() {
        log.info("Running expired token cleanup job");
        refreshTokenRepository.deleteExpiredTokens(LocalDateTime.now());
        log.info("Expired tokens cleanup completed");
    }
}
