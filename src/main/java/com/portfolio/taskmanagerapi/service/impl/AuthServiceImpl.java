package com.portfolio.taskmanagerapi.service.impl;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.portfolio.taskmanagerapi.dto.request.LoginRequest;
import com.portfolio.taskmanagerapi.dto.request.RefreshTokenRequest;
import com.portfolio.taskmanagerapi.dto.request.RegisterRequest;
import com.portfolio.taskmanagerapi.dto.response.AuthResponse;
import com.portfolio.taskmanagerapi.dto.response.UserResponse;
import com.portfolio.taskmanagerapi.entity.RefreshToken;
import com.portfolio.taskmanagerapi.entity.Role;
import com.portfolio.taskmanagerapi.entity.User;
import com.portfolio.taskmanagerapi.exception.DuplicateResourceException;
import com.portfolio.taskmanagerapi.exception.InvalidTokenException;
import com.portfolio.taskmanagerapi.mapper.UserMapper;
import com.portfolio.taskmanagerapi.repository.RefreshTokenRepository;
import com.portfolio.taskmanagerapi.repository.UserRepository;
import com.portfolio.taskmanagerapi.security.JwtTokenProvider;
import com.portfolio.taskmanagerapi.security.UserPrincipal;
import com.portfolio.taskmanagerapi.service.AuthService;
import com.portfolio.taskmanagerapi.service.EmailService;
import com.portfolio.taskmanagerapi.service.RoleService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RoleService roleService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        Role memberRole = roleService.findByName("MEMBER");
        Set<Role> roles = new HashSet<>();
        roles.add(memberRole);

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .enabled(true)
                .roles(roles)
                .build();

        user = userRepository.save(user);
        log.info("User registered successfully with id: {}", user.getId());

        try {
            emailService.sendWelcomeEmail(user);
        } catch (Exception e) {
            log.warn("Failed to send welcome email to user: {}", user.getEmail(), e);
        }

        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("User login attempt with email: {}", request.getEmail());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String accessToken = jwtTokenProvider.generateAccessToken(userPrincipal);
        String refreshToken = createRefreshToken(userPrincipal.getId());

        User user = userRepository.findById(userPrincipal.getId()).orElseThrow();
        UserResponse userResponse = userMapper.toResponse(user);

        log.info("User logged in successfully: {}", request.getEmail());
        return AuthResponse.of(accessToken, refreshToken, userResponse);
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        log.info("Refreshing access token");

        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));

        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new InvalidTokenException("Refresh token has expired");
        }

        User user = refreshToken.getUser();
        UserPrincipal userPrincipal = UserPrincipal.create(user);
        String newAccessToken = jwtTokenProvider.generateAccessToken(userPrincipal);

        UserResponse userResponse = userMapper.toResponse(user);
        return AuthResponse.of(newAccessToken, request.getRefreshToken(), userResponse);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        log.info("Logging out user");
        refreshTokenRepository.deleteByToken(refreshToken);
    }

    private String createRefreshToken(java.util.UUID userId) {
        User user = userRepository.findById(userId).orElseThrow();

        RefreshToken refreshToken = RefreshToken.builder()
                .token(jwtTokenProvider.generateRefreshToken())
                .user(user)
                .expiryDate(LocalDateTime.now().plusSeconds(jwtTokenProvider.getRefreshTokenExpiration() / 1000))
                .build();

        refreshTokenRepository.save(refreshToken);
        return refreshToken.getToken();
    }
}
