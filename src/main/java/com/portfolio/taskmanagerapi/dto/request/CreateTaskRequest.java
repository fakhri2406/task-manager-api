package com.portfolio.taskmanagerapi.dto.request;

import com.portfolio.taskmanagerapi.entity.enums.Priority;
import com.portfolio.taskmanagerapi.entity.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTaskRequest {
    @NotBlank(message = "Task title is required")
    @Size(max = 255, message = "Task title must not exceed 255 characters")
    private String title;

    private String description;

    private Priority priority;

    private Status status;

    private LocalDate dueDate;

    private UUID assigneeId;
}
