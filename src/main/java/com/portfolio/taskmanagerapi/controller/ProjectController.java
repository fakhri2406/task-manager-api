package com.portfolio.taskmanagerapi.controller;

import com.portfolio.taskmanagerapi.dto.request.AddMemberRequest;
import com.portfolio.taskmanagerapi.dto.request.CreateProjectRequest;
import com.portfolio.taskmanagerapi.dto.request.UpdateProjectRequest;
import com.portfolio.taskmanagerapi.dto.response.MemberResponse;
import com.portfolio.taskmanagerapi.dto.response.MessageResponse;
import com.portfolio.taskmanagerapi.dto.response.PagedResponse;
import com.portfolio.taskmanagerapi.dto.response.ProjectDetailResponse;
import com.portfolio.taskmanagerapi.dto.response.ProjectResponse;
import com.portfolio.taskmanagerapi.security.CurrentUser;
import com.portfolio.taskmanagerapi.security.UserPrincipal;
import com.portfolio.taskmanagerapi.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Tag(name = "Projects", description = "Project management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {
    private final ProjectService projectService;

    @PostMapping
    @Operation(summary = "Create a new project")
    public ResponseEntity<ProjectResponse> createProject(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody CreateProjectRequest request) {
        ProjectResponse response = projectService.createProject(request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Get all projects for current user")
    public ResponseEntity<PagedResponse<ProjectResponse>> getProjects(
            @CurrentUser UserPrincipal currentUser,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PagedResponse<ProjectResponse> response = projectService.getProjects(currentUser.getId(), pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get project by ID")
    public ResponseEntity<ProjectDetailResponse> getProject(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable UUID id) {
        ProjectDetailResponse response = projectService.getProjectById(id, currentUser.getId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update project")
    public ResponseEntity<ProjectResponse> updateProject(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProjectRequest request) {
        ProjectResponse response = projectService.updateProject(id, request, currentUser.getId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete project")
    public ResponseEntity<MessageResponse> deleteProject(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable UUID id) {
        projectService.deleteProject(id, currentUser.getId());
        return ResponseEntity.ok(MessageResponse.of("Project deleted successfully"));
    }

    @PostMapping("/{id}/members")
    @Operation(summary = "Add member to project")
    public ResponseEntity<MemberResponse> addMember(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable UUID id,
            @Valid @RequestBody AddMemberRequest request) {
        MemberResponse response = projectService.addMember(id, request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}/members/{userId}")
    @Operation(summary = "Remove member from project")
    public ResponseEntity<MessageResponse> removeMember(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable UUID id,
            @PathVariable UUID userId) {
        projectService.removeMember(id, userId, currentUser.getId());
        return ResponseEntity.ok(MessageResponse.of("Member removed successfully"));
    }

    @GetMapping("/{id}/members")
    @Operation(summary = "Get project members")
    public ResponseEntity<List<MemberResponse>> getMembers(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable UUID id) {
        List<MemberResponse> response = projectService.getMembers(id, currentUser.getId());
        return ResponseEntity.ok(response);
    }
}
