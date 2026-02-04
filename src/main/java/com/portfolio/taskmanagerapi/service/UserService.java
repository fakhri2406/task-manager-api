package com.portfolio.taskmanagerapi.service;

import com.portfolio.taskmanagerapi.dto.request.UpdatePasswordRequest;
import com.portfolio.taskmanagerapi.dto.request.UpdateProfileRequest;
import com.portfolio.taskmanagerapi.dto.request.UpdateUserRolesRequest;
import com.portfolio.taskmanagerapi.dto.response.PagedResponse;
import com.portfolio.taskmanagerapi.dto.response.UserResponse;
import com.portfolio.taskmanagerapi.entity.User;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface UserService {
    UserResponse getCurrentUser(UUID userId);

    UserResponse updateProfile(UUID userId, UpdateProfileRequest request);

    void updatePassword(UUID userId, UpdatePasswordRequest request);

    PagedResponse<UserResponse> getAllUsers(Pageable pageable);

    UserResponse getUserById(UUID id);

    UserResponse updateUserRoles(UUID userId, UpdateUserRolesRequest request);

    List<UserResponse> searchUsers(String query);

    User findById(UUID id);

    User findByEmail(String email);
}
