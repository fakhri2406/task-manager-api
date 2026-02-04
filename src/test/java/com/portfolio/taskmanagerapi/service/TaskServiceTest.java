package com.portfolio.taskmanagerapi.service;

import java.time.LocalDate;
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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.portfolio.taskmanagerapi.dto.request.CreateTaskRequest;
import com.portfolio.taskmanagerapi.dto.response.TaskResponse;
import com.portfolio.taskmanagerapi.dto.response.UserSummaryResponse;
import com.portfolio.taskmanagerapi.entity.Project;
import com.portfolio.taskmanagerapi.entity.Task;
import com.portfolio.taskmanagerapi.entity.User;
import com.portfolio.taskmanagerapi.entity.enums.Priority;
import com.portfolio.taskmanagerapi.entity.enums.Status;
import com.portfolio.taskmanagerapi.exception.ResourceNotFoundException;
import com.portfolio.taskmanagerapi.mapper.CommentMapper;
import com.portfolio.taskmanagerapi.mapper.TaskMapper;
import com.portfolio.taskmanagerapi.repository.CommentRepository;
import com.portfolio.taskmanagerapi.repository.TaskActivityRepository;
import com.portfolio.taskmanagerapi.repository.TaskRepository;
import com.portfolio.taskmanagerapi.service.impl.TaskServiceImpl;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {
    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskActivityRepository taskActivityRepository;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private ProjectService projectService;

    @Mock
    private UserService userService;

    @Mock
    private NotificationService notificationService;

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private CommentMapper commentMapper;

    @InjectMocks
    private TaskServiceImpl taskService;

    private User creator;
    private Project project;
    private Task task;
    private UUID userId;
    private UUID projectId;
    private UUID taskId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        projectId = UUID.randomUUID();
        taskId = UUID.randomUUID();

        creator = User.builder()
                .id(userId)
                .email("creator@example.com")
                .firstName("John")
                .lastName("Doe")
                .build();

        project = Project.builder()
                .id(projectId)
                .name("Test Project")
                .owner(creator)
                .members(new HashSet<>())
                .tasks(new HashSet<>())
                .build();

        task = Task.builder()
                .id(taskId)
                .title("Test Task")
                .description("Test Description")
                .priority(Priority.MEDIUM)
                .status(Status.TODO)
                .project(project)
                .createdBy(creator)
                .comments(new HashSet<>())
                .activities(new HashSet<>())
                .build();
    }

    @Test
    @DisplayName("Should create task successfully")
    void createTask_Success() {
        CreateTaskRequest request = CreateTaskRequest.builder()
                .title("Test Task")
                .description("Test Description")
                .priority(Priority.MEDIUM)
                .status(Status.TODO)
                .dueDate(LocalDate.now().plusDays(7))
                .build();

        TaskResponse expectedResponse = TaskResponse.builder()
                .id(taskId)
                .title("Test Task")
                .description("Test Description")
                .priority(Priority.MEDIUM)
                .status(Status.TODO)
                .projectId(projectId)
                .createdBy(UserSummaryResponse.builder()
                        .id(userId)
                        .email("creator@example.com")
                        .build())
                .build();

        doNothing().when(projectService).validateUserAccess(projectId, userId);
        when(projectService.findById(projectId)).thenReturn(project);
        when(userService.findById(userId)).thenReturn(creator);
        when(taskMapper.toEntity(request)).thenReturn(task);
        when(taskRepository.save(any(Task.class))).thenReturn(task);
        when(taskActivityRepository.save(any())).thenReturn(null);
        when(taskMapper.toResponse(task)).thenReturn(expectedResponse);

        TaskResponse result = taskService.createTask(projectId, request, userId);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test Task");
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    @DisplayName("Should get task by ID successfully")
    void findById_Success() {
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));

        Task result = taskService.findById(taskId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(taskId);
    }

    @Test
    @DisplayName("Should throw exception when task not found")
    void findById_NotFound() {
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.findById(taskId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should delete task successfully")
    void deleteTask_Success() {
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        doNothing().when(projectService).validateUserAccess(projectId, userId);

        taskService.deleteTask(taskId, userId);

        verify(taskRepository).delete(task);
    }
}
