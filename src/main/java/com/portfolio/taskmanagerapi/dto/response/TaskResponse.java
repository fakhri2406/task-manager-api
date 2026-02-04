package com.portfolio.taskmanagerapi.dto.response;

import com.portfolio.taskmanagerapi.entity.enums.Priority;
import com.portfolio.taskmanagerapi.entity.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {
    private UUID id;
    private String title;
    private String description;
    private Priority priority;
    private Status status;
    private LocalDate dueDate;
    private UUID projectId;
    private UserSummaryResponse assignee;
    private UserSummaryResponse createdBy;
    private int commentCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
