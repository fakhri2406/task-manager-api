package com.portfolio.taskmanagerapi.service;

import com.portfolio.taskmanagerapi.dto.request.AddMemberRequest;
import com.portfolio.taskmanagerapi.dto.request.CreateProjectRequest;
import com.portfolio.taskmanagerapi.dto.request.UpdateProjectRequest;
import com.portfolio.taskmanagerapi.dto.response.MemberResponse;
import com.portfolio.taskmanagerapi.dto.response.PagedResponse;
import com.portfolio.taskmanagerapi.dto.response.ProjectDetailResponse;
import com.portfolio.taskmanagerapi.dto.response.ProjectResponse;
import com.portfolio.taskmanagerapi.entity.Project;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ProjectService {
    ProjectResponse createProject(CreateProjectRequest request, UUID ownerId);

    PagedResponse<ProjectResponse> getProjects(UUID userId, Pageable pageable);

    ProjectDetailResponse getProjectById(UUID id, UUID userId);

    ProjectResponse updateProject(UUID id, UpdateProjectRequest request, UUID userId);

    void deleteProject(UUID id, UUID userId);

    MemberResponse addMember(UUID projectId, AddMemberRequest request, UUID userId);

    void removeMember(UUID projectId, UUID memberUserId, UUID userId);

    List<MemberResponse> getMembers(UUID projectId, UUID userId);

    Project findById(UUID id);

    boolean isUserMemberOfProject(UUID projectId, UUID userId);

    void validateUserAccess(UUID projectId, UUID userId);
}
