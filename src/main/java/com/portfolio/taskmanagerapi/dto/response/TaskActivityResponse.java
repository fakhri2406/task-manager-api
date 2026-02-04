package com.portfolio.taskmanagerapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskActivityResponse {
    private UUID id;
    private UserSummaryResponse user;
    private String action;
    private String oldValue;
    private String newValue;
    private LocalDateTime createdAt;
}
