package com.portfolio.taskmanagerapi.service;

import com.portfolio.taskmanagerapi.dto.request.AssignTaskRequest;
import com.portfolio.taskmanagerapi.dto.request.CreateTaskRequest;
import com.portfolio.taskmanagerapi.dto.request.TaskFilterRequest;
import com.portfolio.taskmanagerapi.dto.request.UpdateTaskRequest;
import com.portfolio.taskmanagerapi.dto.response.PagedResponse;
import com.portfolio.taskmanagerapi.dto.response.TaskActivityResponse;
import com.portfolio.taskmanagerapi.dto.response.TaskDetailResponse;
import com.portfolio.taskmanagerapi.dto.response.TaskResponse;
import com.portfolio.taskmanagerapi.entity.Task;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface TaskService {
    TaskResponse createTask(UUID projectId, CreateTaskRequest request, UUID userId);

    PagedResponse<TaskResponse> getTasks(TaskFilterRequest filter, UUID userId, Pageable pageable);

    TaskDetailResponse getTaskById(UUID taskId, UUID userId);

    TaskResponse updateTask(UUID taskId, UpdateTaskRequest request, UUID userId);

    void deleteTask(UUID taskId, UUID userId);

    TaskResponse assignTask(UUID taskId, AssignTaskRequest request, UUID userId);

    PagedResponse<TaskActivityResponse> getTaskActivities(UUID taskId, UUID userId, Pageable pageable);

    Task findById(UUID id);
}
