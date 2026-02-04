package com.portfolio.taskmanagerapi.service.impl;

import com.portfolio.taskmanagerapi.dto.request.CreateCommentRequest;
import com.portfolio.taskmanagerapi.dto.request.UpdateCommentRequest;
import com.portfolio.taskmanagerapi.dto.response.CommentResponse;
import com.portfolio.taskmanagerapi.dto.response.PagedResponse;
import com.portfolio.taskmanagerapi.entity.Comment;
import com.portfolio.taskmanagerapi.entity.Task;
import com.portfolio.taskmanagerapi.entity.User;
import com.portfolio.taskmanagerapi.exception.ForbiddenException;
import com.portfolio.taskmanagerapi.exception.ResourceNotFoundException;
import com.portfolio.taskmanagerapi.mapper.CommentMapper;
import com.portfolio.taskmanagerapi.repository.CommentRepository;
import com.portfolio.taskmanagerapi.service.CommentService;
import com.portfolio.taskmanagerapi.service.NotificationService;
import com.portfolio.taskmanagerapi.service.ProjectService;
import com.portfolio.taskmanagerapi.service.TaskService;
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
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final TaskService taskService;
    private final UserService userService;
    private final ProjectService projectService;
    private final NotificationService notificationService;
    private final CommentMapper commentMapper;

    @Override
    @Transactional
    public CommentResponse createComment(UUID taskId, CreateCommentRequest request, UUID userId) {
        log.info("Creating comment for task: {}", taskId);

        Task task = taskService.findById(taskId);
        projectService.validateUserAccess(task.getProject().getId(), userId);
        User author = userService.findById(userId);

        Comment comment = commentMapper.toEntity(request);
        comment.setTask(task);
        comment.setAuthor(author);

        comment = commentRepository.save(comment);

        notificationService.notifyTaskCommented(task, author);

        log.info("Comment created with id: {}", comment.getId());
        return commentMapper.toResponse(comment);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CommentResponse> getComments(UUID taskId, UUID userId, Pageable pageable) {
        Task task = taskService.findById(taskId);
        projectService.validateUserAccess(task.getProject().getId(), userId);

        Page<Comment> comments = commentRepository.findByTaskIdWithAuthor(taskId, pageable);
        List<CommentResponse> commentResponses = comments.getContent().stream()
                .map(commentMapper::toResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(comments, commentResponses);
    }

    @Override
    @Transactional
    public CommentResponse updateComment(UUID commentId, UpdateCommentRequest request, UUID userId) {
        log.info("Updating comment: {}", commentId);

        Comment comment = findById(commentId);
        validateCommentOwnership(comment, userId);

        comment.setContent(request.getContent());
        comment = commentRepository.save(comment);

        return commentMapper.toResponse(comment);
    }

    @Override
    @Transactional
    public void deleteComment(UUID commentId, UUID userId) {
        log.info("Deleting comment: {}", commentId);

        Comment comment = findById(commentId);
        validateCommentOwnership(comment, userId);

        commentRepository.delete(comment);
        log.info("Comment deleted: {}", commentId);
    }

    private Comment findById(UUID id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id.toString()));
    }

    private void validateCommentOwnership(Comment comment, UUID userId) {
        if (!comment.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException("You can only modify your own comments");
        }
    }
}
