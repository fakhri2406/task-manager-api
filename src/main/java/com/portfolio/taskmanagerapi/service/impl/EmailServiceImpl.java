package com.portfolio.taskmanagerapi.service.impl;

import com.portfolio.taskmanagerapi.entity.Task;
import com.portfolio.taskmanagerapi.entity.User;
import com.portfolio.taskmanagerapi.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username:noreply@taskmanager.com}")
    private String fromEmail;

    @Value("${spring.application.name:Task Manager}")
    private String applicationName;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");

    @Override
    @Async
    public void sendWelcomeEmail(User user) {
        log.info("Sending welcome email to: {}", user.getEmail());

        Context context = new Context();
        context.setVariable("firstName", user.getFirstName());
        context.setVariable("applicationName", applicationName);
        context.setVariable("loginUrl", frontendUrl + "/login");

        String htmlContent = templateEngine.process("email/welcome", context);
        String subject = "Welcome to " + applicationName + "!";

        sendHtmlEmail(user.getEmail(), subject, htmlContent);
    }

    @Override
    @Async
    public void sendTaskAssignmentEmail(User assignee, Task task) {
        log.info("Sending task assignment email to: {}", assignee.getEmail());

        Context context = new Context();
        context.setVariable("firstName", assignee.getFirstName());
        context.setVariable("applicationName", applicationName);
        context.setVariable("taskTitle", task.getTitle());
        context.setVariable("taskDescription", task.getDescription() != null ? task.getDescription() : "No description provided");
        context.setVariable("priority", task.getPriority().name());
        context.setVariable("dueDate", task.getDueDate() != null ? task.getDueDate().format(DATE_FORMATTER) : "No due date");
        context.setVariable("projectName", task.getProject().getName());
        context.setVariable("taskUrl", frontendUrl + "/projects/" + task.getProject().getId() + "/tasks/" + task.getId());

        String htmlContent = templateEngine.process("email/task-assignment", context);
        String subject = "New Task Assignment: " + task.getTitle();

        sendHtmlEmail(assignee.getEmail(), subject, htmlContent);
    }

    @Override
    @Async
    public void sendDeadlineReminderEmail(User user, Task task) {
        log.info("Sending deadline reminder email to: {}", user.getEmail());

        Context context = new Context();
        context.setVariable("firstName", user.getFirstName());
        context.setVariable("applicationName", applicationName);
        context.setVariable("taskTitle", task.getTitle());
        context.setVariable("dueDate", task.getDueDate() != null ? task.getDueDate().format(DATE_FORMATTER) : "No due date");
        context.setVariable("status", task.getStatus().name());
        context.setVariable("priority", task.getPriority().name());
        context.setVariable("projectName", task.getProject().getName());
        context.setVariable("taskUrl", frontendUrl + "/projects/" + task.getProject().getId() + "/tasks/" + task.getId());

        String htmlContent = templateEngine.process("email/deadline-reminder", context);
        String subject = "⏰ Deadline Reminder: " + task.getTitle();

        sendHtmlEmail(user.getEmail(), subject, htmlContent);
    }

    @Override
    @Async
    public void sendEmail(String to, String subject, String content) {
        sendHtmlEmail(to, subject, content);
    }

    private void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(mimeMessage);
            log.info("HTML email sent successfully to: {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send HTML email to: {}", to, e);
        }
    }
}
