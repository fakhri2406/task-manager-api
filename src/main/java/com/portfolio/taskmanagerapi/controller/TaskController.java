package com.portfolio.taskmanagerapi.controller;

import com.portfolio.taskmanagerapi.dto.request.AssignTaskRequest;
import com.portfolio.taskmanagerapi.dto.request.CreateTaskRequest;
import com.portfolio.taskmanagerapi.dto.request.TaskFilterRequest;
import com.portfolio.taskmanagerapi.dto.request.UpdateTaskRequest;
import com.portfolio.taskmanagerapi.dto.response.*;
import com.portfolio.taskmanagerapi.entity.enums.Priority;
import com.portfolio.taskmanagerapi.entity.enums.Status;
import com.portfolio.taskmanagerapi.security.CurrentUser;
import com.portfolio.taskmanagerapi.security.UserPrincipal;
import com.portfolio.taskmanagerapi.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {
    private final TaskService taskService;

    @PostMapping
    @Operation(summary = "Create a new task")
    public ResponseEntity<TaskResponse> createTask(
        @CurrentUser UserPrincipal currentUser,
        @PathVariable UUID projectId,
        @Valid @RequestBody CreateTaskRequest request) {
        TaskResponse response = taskService.createTask(projectId, request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Get tasks with filters")
    public ResponseEntity<PagedResponse<TaskResponse>> getTasks(
        @CurrentUser UserPrincipal currentUser,
        @PathVariable UUID projectId,
        @RequestParam(required = false) Status status,
        @RequestParam(required = false) Priority priority,
        @RequestParam(required = false) UUID assigneeId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDateFrom,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDateTo,
        @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        TaskFilterRequest filter = TaskFilterRequest.builder()
            .projectId(projectId)
            .status(status)
            .priority(priority)
            .assigneeId(assigneeId)
            .dueDateFrom(dueDateFrom)
            .dueDateTo(dueDateTo)
            .build();
        PagedResponse<TaskResponse> response = taskService.getTasks(filter, currentUser.getId(), pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{taskId}")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<TaskDetailResponse> getTask(
        @CurrentUser UserPrincipal currentUser,
        @PathVariable UUID projectId,
        @PathVariable UUID taskId) {
        TaskDetailResponse response = taskService.getTaskById(taskId, currentUser.getId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{taskId}")
    @Operation(summary = "Update task")
    public ResponseEntity<TaskResponse> updateTask(
        @CurrentUser UserPrincipal currentUser,
        @PathVariable UUID projectId,
        @PathVariable UUID taskId,
        @Valid @RequestBody UpdateTaskRequest request) {
        TaskResponse response = taskService.updateTask(taskId, request, currentUser.getId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{taskId}")
    @Operation(summary = "Delete task")
    public ResponseEntity<MessageResponse> deleteTask(
        @CurrentUser UserPrincipal currentUser,
        @PathVariable UUID projectId,
        @PathVariable UUID taskId) {
        taskService.deleteTask(taskId, currentUser.getId());
        return ResponseEntity.ok(MessageResponse.of("Task deleted successfully"));
    }

    @PutMapping("/{taskId}/assign")
    @Operation(summary = "Assign task to user")
    public ResponseEntity<TaskResponse> assignTask(
        @CurrentUser UserPrincipal currentUser,
        @PathVariable UUID projectId,
        @PathVariable UUID taskId,
        @Valid @RequestBody AssignTaskRequest request) {
        TaskResponse response = taskService.assignTask(taskId, request, currentUser.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{taskId}/activities")
    @Operation(summary = "Get task activity history")
    public ResponseEntity<PagedResponse<TaskActivityResponse>> getTaskActivities(
        @CurrentUser UserPrincipal currentUser,
        @PathVariable UUID projectId,
        @PathVariable UUID taskId,
        @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PagedResponse<TaskActivityResponse> response = taskService.getTaskActivities(taskId, currentUser.getId(), pageable);
        return ResponseEntity.ok(response);
    }
}
