package com.portfolio.taskmanagerapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDetailResponse {
    private UUID id;
    private String name;
    private String description;
    private UserSummaryResponse owner;
    private List<MemberResponse> members;
    private int taskCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
