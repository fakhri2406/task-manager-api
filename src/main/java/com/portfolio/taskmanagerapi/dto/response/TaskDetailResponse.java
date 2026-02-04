package com.portfolio.taskmanagerapi.dto.response;

import com.portfolio.taskmanagerapi.entity.enums.Priority;
import com.portfolio.taskmanagerapi.entity.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskDetailResponse {
    private UUID id;
    private String title;
    private String description;
    private Priority priority;
    private Status status;
    private LocalDate dueDate;
    private UUID projectId;
    private String projectName;
    private UserSummaryResponse assignee;
    private UserSummaryResponse createdBy;
    private List<CommentResponse> recentComments;
    private int commentCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
