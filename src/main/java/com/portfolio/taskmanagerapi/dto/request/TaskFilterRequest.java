package com.portfolio.taskmanagerapi.dto.request;

import com.portfolio.taskmanagerapi.entity.enums.Priority;
import com.portfolio.taskmanagerapi.entity.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskFilterRequest {
    private UUID projectId;
    private Status status;
    private Priority priority;
    private UUID assigneeId;
    private LocalDate dueDateFrom;
    private LocalDate dueDateTo;
}
