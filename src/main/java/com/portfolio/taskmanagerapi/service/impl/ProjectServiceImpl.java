package com.portfolio.taskmanagerapi.service.impl;

import com.portfolio.taskmanagerapi.dto.request.AddMemberRequest;
import com.portfolio.taskmanagerapi.dto.request.CreateProjectRequest;
import com.portfolio.taskmanagerapi.dto.request.UpdateProjectRequest;
import com.portfolio.taskmanagerapi.dto.response.MemberResponse;
import com.portfolio.taskmanagerapi.dto.response.PagedResponse;
import com.portfolio.taskmanagerapi.dto.response.ProjectDetailResponse;
import com.portfolio.taskmanagerapi.dto.response.ProjectResponse;
import com.portfolio.taskmanagerapi.entity.Project;
import com.portfolio.taskmanagerapi.entity.ProjectMember;
import com.portfolio.taskmanagerapi.entity.User;
import com.portfolio.taskmanagerapi.exception.DuplicateResourceException;
import com.portfolio.taskmanagerapi.exception.ForbiddenException;
import com.portfolio.taskmanagerapi.exception.ResourceNotFoundException;
import com.portfolio.taskmanagerapi.mapper.ProjectMapper;
import com.portfolio.taskmanagerapi.mapper.UserMapper;
import com.portfolio.taskmanagerapi.repository.ProjectMemberRepository;
import com.portfolio.taskmanagerapi.repository.ProjectRepository;
import com.portfolio.taskmanagerapi.service.ProjectService;
import com.portfolio.taskmanagerapi.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserService userService;
    private final ProjectMapper projectMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request, UUID ownerId) {
        log.info("Creating project: {} for user: {}", request.getName(), ownerId);

        User owner = userService.findById(ownerId);

        Project project = projectMapper.toEntity(request);
        project.setOwner(owner);

        project = projectRepository.save(project);

        ProjectMember ownerMember = ProjectMember.builder()
                .project(project)
                .user(owner)
                .build();
        projectMemberRepository.save(ownerMember);

        log.info("Project created with id: {}", project.getId());
        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ProjectResponse> getProjects(UUID userId, Pageable pageable) {
        Page<Project> projects = projectRepository.findByUserId(userId, pageable);
        List<ProjectResponse> projectResponses = projects.getContent().stream()
                .map(projectMapper::toResponse)
                .collect(Collectors.toList());
        return PagedResponse.of(projects, projectResponses);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectDetailResponse getProjectById(UUID id, UUID userId) {
        validateUserAccess(id, userId);

        Project project = projectRepository.findByIdWithMembers(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id.toString()));

        ProjectDetailResponse response = projectMapper.toDetailResponse(project);
        List<MemberResponse> members = projectMemberRepository.findByProjectIdWithUser(id).stream()
                .map(userMapper::toMemberResponse)
                .collect(Collectors.toList());
        response.setMembers(members);

        return response;
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(UUID id, UpdateProjectRequest request, UUID userId) {
        log.info("Updating project: {}", id);

        Project project = findById(id);
        validateOwnerAccess(project, userId);

        project.setName(request.getName());
        project.setDescription(request.getDescription());

        project = projectRepository.save(project);
        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional
    public void deleteProject(UUID id, UUID userId) {
        log.info("Deleting project: {}", id);

        Project project = findById(id);
        validateOwnerAccess(project, userId);

        projectRepository.delete(project);
        log.info("Project deleted: {}", id);
    }

    @Override
    @Transactional
    public MemberResponse addMember(UUID projectId, AddMemberRequest request, UUID userId) {
        log.info("Adding member {} to project: {}", request.getUserId(), projectId);

        Project project = findById(projectId);
        validateOwnerAccess(project, userId);

        if (projectMemberRepository.existsByProjectIdAndUserId(projectId, request.getUserId())) {
            throw new DuplicateResourceException("ProjectMember", "userId", request.getUserId().toString());
        }

        User user = userService.findById(request.getUserId());

        ProjectMember member = ProjectMember.builder()
                .project(project)
                .user(user)
                .build();
        member = projectMemberRepository.save(member);

        return userMapper.toMemberResponse(member);
    }

    @Override
    @Transactional
    public void removeMember(UUID projectId, UUID memberUserId, UUID userId) {
        log.info("Removing member {} from project: {}", memberUserId, projectId);

        Project project = findById(projectId);
        validateOwnerAccess(project, userId);

        if (project.getOwner().getId().equals(memberUserId)) {
            throw new ForbiddenException("Cannot remove the project owner from the project");
        }

        projectMemberRepository.deleteByProjectIdAndUserId(projectId, memberUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemberResponse> getMembers(UUID projectId, UUID userId) {
        validateUserAccess(projectId, userId);

        return projectMemberRepository.findByProjectIdWithUser(projectId).stream()
                .map(userMapper::toMemberResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Project findById(UUID id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id.toString()));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUserMemberOfProject(UUID projectId, UUID userId) {
        return projectRepository.isUserMemberOfProject(projectId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public void validateUserAccess(UUID projectId, UUID userId) {
        if (!isUserMemberOfProject(projectId, userId)) {
            throw new ForbiddenException("You don't have access to this project");
        }
    }

    private void validateOwnerAccess(Project project, UUID userId) {
        if (!project.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("Only the project owner can perform this action");
        }
    }
}
