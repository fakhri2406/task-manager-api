package com.portfolio.taskmanagerapi.controller;

import com.portfolio.taskmanagerapi.dto.request.CreateCommentRequest;
import com.portfolio.taskmanagerapi.dto.request.UpdateCommentRequest;
import com.portfolio.taskmanagerapi.dto.response.CommentResponse;
import com.portfolio.taskmanagerapi.dto.response.MessageResponse;
import com.portfolio.taskmanagerapi.dto.response.PagedResponse;
import com.portfolio.taskmanagerapi.security.CurrentUser;
import com.portfolio.taskmanagerapi.security.UserPrincipal;
import com.portfolio.taskmanagerapi.service.CommentService;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
@RequiredArgsConstructor
@Tag(name = "Comments", description = "Comment management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class CommentController {
    private final CommentService commentService;

    @PostMapping
    @Operation(summary = "Add comment to task")
    public ResponseEntity<CommentResponse> createComment(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable UUID taskId,
            @Valid @RequestBody CreateCommentRequest request) {
        CommentResponse response = commentService.createComment(taskId, request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Get task comments")
    public ResponseEntity<PagedResponse<CommentResponse>> getComments(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable UUID taskId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PagedResponse<CommentResponse> response = commentService.getComments(taskId, currentUser.getId(), pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{commentId}")
    @Operation(summary = "Update comment")
    public ResponseEntity<CommentResponse> updateComment(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable UUID taskId,
            @PathVariable UUID commentId,
            @Valid @RequestBody UpdateCommentRequest request) {
        CommentResponse response = commentService.updateComment(commentId, request, currentUser.getId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{commentId}")
    @Operation(summary = "Delete comment")
    public ResponseEntity<MessageResponse> deleteComment(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable UUID taskId,
            @PathVariable UUID commentId) {
        commentService.deleteComment(commentId, currentUser.getId());
        return ResponseEntity.ok(MessageResponse.of("Comment deleted successfully"));
    }
}
