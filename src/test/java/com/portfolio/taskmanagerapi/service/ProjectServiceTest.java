package com.portfolio.taskmanagerapi.service;

import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.portfolio.taskmanagerapi.dto.request.CreateProjectRequest;
import com.portfolio.taskmanagerapi.dto.response.ProjectResponse;
import com.portfolio.taskmanagerapi.dto.response.UserSummaryResponse;
import com.portfolio.taskmanagerapi.entity.Project;
import com.portfolio.taskmanagerapi.entity.ProjectMember;
import com.portfolio.taskmanagerapi.entity.User;
import com.portfolio.taskmanagerapi.exception.ForbiddenException;
import com.portfolio.taskmanagerapi.exception.ResourceNotFoundException;
import com.portfolio.taskmanagerapi.mapper.ProjectMapper;
import com.portfolio.taskmanagerapi.mapper.UserMapper;
import com.portfolio.taskmanagerapi.repository.ProjectMemberRepository;
import com.portfolio.taskmanagerapi.repository.ProjectRepository;
import com.portfolio.taskmanagerapi.service.impl.ProjectServiceImpl;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {
    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @Mock
    private UserService userService;

    @Mock
    private ProjectMapper projectMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private ProjectServiceImpl projectService;

    private User owner;
    private Project project;
    private UUID ownerId;
    private UUID projectId;

    @BeforeEach
    void setUp() {
        ownerId = UUID.randomUUID();
        projectId = UUID.randomUUID();

        owner = User.builder()
                .id(ownerId)
                .email("owner@example.com")
                .firstName("John")
                .lastName("Doe")
                .build();

        project = Project.builder()
                .id(projectId)
                .name("Test Project")
                .description("Test Description")
                .owner(owner)
                .members(new HashSet<>())
                .tasks(new HashSet<>())
                .build();
    }

    @Test
    @DisplayName("Should create project successfully")
    void createProject_Success() {
        CreateProjectRequest request = CreateProjectRequest.builder()
                .name("Test Project")
                .description("Test Description")
                .build();

        ProjectResponse expectedResponse = ProjectResponse.builder()
                .id(projectId)
                .name("Test Project")
                .description("Test Description")
                .owner(UserSummaryResponse.builder()
                        .id(ownerId)
                        .email("owner@example.com")
                        .build())
                .build();

        when(userService.findById(ownerId)).thenReturn(owner);
        when(projectMapper.toEntity(request)).thenReturn(project);
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(projectMemberRepository.save(any(ProjectMember.class))).thenReturn(null);
        when(projectMapper.toResponse(project)).thenReturn(expectedResponse);

        ProjectResponse result = projectService.createProject(request, ownerId);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Test Project");
        verify(projectRepository).save(any(Project.class));
        verify(projectMemberRepository).save(any(ProjectMember.class));
    }

    @Test
    @DisplayName("Should get project by ID successfully")
    void findById_Success() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        Project result = projectService.findById(projectId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(projectId);
    }

    @Test
    @DisplayName("Should throw exception when project not found")
    void findById_NotFound() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.findById(projectId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should delete project successfully when user is owner")
    void deleteProject_Success() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        projectService.deleteProject(projectId, ownerId);

        verify(projectRepository).delete(project);
    }

    @Test
    @DisplayName("Should throw exception when non-owner tries to delete project")
    void deleteProject_Forbidden() {
        UUID otherUserId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.deleteProject(projectId, otherUserId))
                .isInstanceOf(ForbiddenException.class);
    }
}
