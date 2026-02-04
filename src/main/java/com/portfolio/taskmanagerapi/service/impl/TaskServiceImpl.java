package com.portfolio.taskmanagerapi.service.impl;

import com.portfolio.taskmanagerapi.dto.request.AssignTaskRequest;
import com.portfolio.taskmanagerapi.dto.request.CreateTaskRequest;
import com.portfolio.taskmanagerapi.dto.request.UpdateTaskRequest;
import com.portfolio.taskmanagerapi.dto.response.CommentResponse;
import com.portfolio.taskmanagerapi.dto.response.PagedResponse;
import com.portfolio.taskmanagerapi.dto.response.TaskActivityResponse;
import com.portfolio.taskmanagerapi.dto.response.TaskDetailResponse;
import com.portfolio.taskmanagerapi.dto.response.TaskResponse;
import com.portfolio.taskmanagerapi.entity.Project;
import com.portfolio.taskmanagerapi.entity.Task;
import com.portfolio.taskmanagerapi.entity.TaskActivity;
import com.portfolio.taskmanagerapi.entity.User;
import com.portfolio.taskmanagerapi.entity.enums.Priority;
import com.portfolio.taskmanagerapi.entity.enums.Status;
import com.portfolio.taskmanagerapi.exception.ResourceNotFoundException;
import com.portfolio.taskmanagerapi.mapper.CommentMapper;
import com.portfolio.taskmanagerapi.mapper.TaskMapper;
import com.portfolio.taskmanagerapi.repository.CommentRepository;
import com.portfolio.taskmanagerapi.repository.TaskActivityRepository;
import com.portfolio.taskmanagerapi.repository.TaskRepository;
import com.portfolio.taskmanagerapi.service.NotificationService;
import com.portfolio.taskmanagerapi.service.ProjectService;
import com.portfolio.taskmanagerapi.service.TaskService;
import com.portfolio.taskmanagerapi.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepository;
    private final TaskActivityRepository taskActivityRepository;
    private final CommentRepository commentRepository;
    private final ProjectService projectService;
    private final UserService userService;
    private final NotificationService notificationService;
    private final TaskMapper taskMapper;
    private final CommentMapper commentMapper;

    @Override
    @Transactional
    public TaskResponse createTask(UUID projectId, CreateTaskRequest request, UUID userId) {
        log.info("Creating task in project: {}", projectId);

        projectService.validateUserAccess(projectId, userId);

        Project project = projectService.findById(projectId);
        User creator = userService.findById(userId);

        Task task = taskMapper.toEntity(request);
        task.setProject(project);
        task.setCreatedBy(creator);

        if (request.getPriority() == null) {
            task.setPriority(Priority.MEDIUM);
        }
        if (request.getStatus() == null) {
            task.setStatus(Status.TODO);
        }

        if (request.getAssigneeId() != null) {
            User assignee = userService.findById(request.getAssigneeId());
            task.setAssignee(assignee);
        }

        task = taskRepository.save(task);

        recordActivity(task, creator, "CREATED", null, task.getTitle());

        if (task.getAssignee() != null && !task.getAssignee().getId().equals(userId)) {
            notificationService.notifyTaskAssigned(task, task.getAssignee());
        }

        log.info("Task created with id: {}", task.getId());
        return taskMapper.toResponse(task);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<TaskResponse> getTasks(UUID projectId, UUID userId, Status status, Priority priority,
                                                 UUID assigneeId, LocalDate dueDateFrom, LocalDate dueDateTo,
                                                 Pageable pageable) {
        projectService.validateUserAccess(projectId, userId);

        Page<Task> tasks = taskRepository.findByProjectIdWithFilters(
                projectId, status, priority, assigneeId, dueDateFrom, dueDateTo, pageable);

        List<TaskResponse> taskResponses = tasks.getContent().stream()
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(tasks, taskResponses);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskDetailResponse getTaskById(UUID taskId, UUID userId) {
        Task task = findById(taskId);
        projectService.validateUserAccess(task.getProject().getId(), userId);

        TaskDetailResponse response = taskMapper.toDetailResponse(task);

        List<CommentResponse> recentComments = commentRepository
                .findByTaskIdWithAuthor(taskId, PageRequest.of(0, 5))
                .getContent().stream()
                .map(commentMapper::toResponse)
                .collect(Collectors.toList());
        response.setRecentComments(recentComments);

        return response;
    }

    @Override
    @Transactional
    public TaskResponse updateTask(UUID taskId, UpdateTaskRequest request, UUID userId) {
        log.info("Updating task: {}", taskId);

        Task task = findById(taskId);
        projectService.validateUserAccess(task.getProject().getId(), userId);
        User user = userService.findById(userId);

        if (!task.getTitle().equals(request.getTitle())) {
            recordActivity(task, user, "TITLE_CHANGED", task.getTitle(), request.getTitle());
        }
        if (task.getStatus() != request.getStatus()) {
            recordActivity(task, user, "STATUS_CHANGED", task.getStatus().name(), request.getStatus().name());
        }
        if (task.getPriority() != request.getPriority()) {
            recordActivity(task, user, "PRIORITY_CHANGED", task.getPriority().name(), request.getPriority().name());
        }

        User previousAssignee = task.getAssignee();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());

        if (request.getAssigneeId() != null) {
            User newAssignee = userService.findById(request.getAssigneeId());
            if (previousAssignee == null || !previousAssignee.getId().equals(newAssignee.getId())) {
                task.setAssignee(newAssignee);
                recordActivity(task, user, "ASSIGNEE_CHANGED",
                        previousAssignee != null ? previousAssignee.getFullName() : "Unassigned",
                        newAssignee.getFullName());
                notificationService.notifyTaskAssigned(task, newAssignee);
            }
        } else {
            if (previousAssignee != null) {
                task.setAssignee(null);
                recordActivity(task, user, "ASSIGNEE_CHANGED", previousAssignee.getFullName(), "Unassigned");
            }
        }

        task = taskRepository.save(task);

        notificationService.notifyTaskUpdated(task);

        return taskMapper.toResponse(task);
    }

    @Override
    @Transactional
    public void deleteTask(UUID taskId, UUID userId) {
        log.info("Deleting task: {}", taskId);

        Task task = findById(taskId);
        projectService.validateUserAccess(task.getProject().getId(), userId);

        taskRepository.delete(task);
        log.info("Task deleted: {}", taskId);
    }

    @Override
    @Transactional
    public TaskResponse assignTask(UUID taskId, AssignTaskRequest request, UUID userId) {
        log.info("Assigning task: {} to user: {}", taskId, request.getAssigneeId());

        Task task = findById(taskId);
        projectService.validateUserAccess(task.getProject().getId(), userId);
        User user = userService.findById(userId);

        User previousAssignee = task.getAssignee();
        User newAssignee = request.getAssigneeId() != null ? userService.findById(request.getAssigneeId()) : null;

        task.setAssignee(newAssignee);

        recordActivity(task, user, "ASSIGNEE_CHANGED",
                previousAssignee != null ? previousAssignee.getFullName() : "Unassigned",
                newAssignee != null ? newAssignee.getFullName() : "Unassigned");

        task = taskRepository.save(task);

        if (newAssignee != null && !newAssignee.getId().equals(userId)) {
            notificationService.notifyTaskAssigned(task, newAssignee);
        }

        return taskMapper.toResponse(task);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<TaskActivityResponse> getTaskActivities(UUID taskId, UUID userId, Pageable pageable) {
        Task task = findById(taskId);
        projectService.validateUserAccess(task.getProject().getId(), userId);

        Page<TaskActivity> activities = taskActivityRepository.findByTaskIdWithUser(taskId, pageable);
        List<TaskActivityResponse> activityResponses = activities.getContent().stream()
                .map(taskMapper::toActivityResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(activities, activityResponses);
    }

    @Override
    @Transactional(readOnly = true)
    public Task findById(UUID id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id.toString()));
    }

    private void recordActivity(Task task, User user, String action, String oldValue, String newValue) {
        TaskActivity activity = TaskActivity.builder()
                .task(task)
                .user(user)
                .action(action)
                .oldValue(oldValue)
                .newValue(newValue)
                .build();
        taskActivityRepository.save(activity);
    }
}
