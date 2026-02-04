package com.portfolio.taskmanagerapi.service;

import com.portfolio.taskmanagerapi.dto.request.LoginRequest;
import com.portfolio.taskmanagerapi.dto.request.RefreshTokenRequest;
import com.portfolio.taskmanagerapi.dto.request.RegisterRequest;
import com.portfolio.taskmanagerapi.dto.response.AuthResponse;
import com.portfolio.taskmanagerapi.dto.response.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(String refreshToken);
}
