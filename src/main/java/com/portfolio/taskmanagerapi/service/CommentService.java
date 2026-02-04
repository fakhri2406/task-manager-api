package com.portfolio.taskmanagerapi.service;

import com.portfolio.taskmanagerapi.dto.request.CreateCommentRequest;
import com.portfolio.taskmanagerapi.dto.request.UpdateCommentRequest;
import com.portfolio.taskmanagerapi.dto.response.CommentResponse;
import com.portfolio.taskmanagerapi.dto.response.PagedResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CommentService {
    CommentResponse createComment(UUID taskId, CreateCommentRequest request, UUID userId);

    PagedResponse<CommentResponse> getComments(UUID taskId, UUID userId, Pageable pageable);

    CommentResponse updateComment(UUID commentId, UpdateCommentRequest request, UUID userId);

    void deleteComment(UUID commentId, UUID userId);
}
