package com.portfolio.taskmanagerapi.service;

import com.portfolio.taskmanagerapi.dto.request.UpdatePasswordRequest;
import com.portfolio.taskmanagerapi.dto.request.UpdateProfileRequest;
import com.portfolio.taskmanagerapi.dto.response.UserResponse;
import com.portfolio.taskmanagerapi.entity.Role;
import com.portfolio.taskmanagerapi.entity.User;
import com.portfolio.taskmanagerapi.exception.InvalidRequestException;
import com.portfolio.taskmanagerapi.exception.ResourceNotFoundException;
import com.portfolio.taskmanagerapi.mapper.UserMapper;
import com.portfolio.taskmanagerapi.repository.UserRepository;
import com.portfolio.taskmanagerapi.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleService roleService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        Role memberRole = Role.builder()
                .id(1L)
                .name("MEMBER")
                .build();

        user = User.builder()
                .id(userId)
                .email("test@example.com")
                .password("encodedPassword")
                .firstName("John")
                .lastName("Doe")
                .enabled(true)
                .roles(Set.of(memberRole))
                .build();
    }

    @Test
    @DisplayName("Should get current user successfully")
    void getCurrentUser_Success() {
        UserResponse expectedResponse = UserResponse.builder()
                .id(userId)
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(expectedResponse);

        UserResponse result = userService.getCurrentUser(userId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(userId);
        assertThat(result.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void getCurrentUser_NotFound() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getCurrentUser(userId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should update profile successfully")
    void updateProfile_Success() {
        UpdateProfileRequest request = UpdateProfileRequest.builder()
                .firstName("Jane")
                .lastName("Smith")
                .build();

        UserResponse expectedResponse = UserResponse.builder()
                .id(userId)
                .firstName("Jane")
                .lastName("Smith")
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toResponse(any(User.class))).thenReturn(expectedResponse);

        UserResponse result = userService.updateProfile(userId, request);

        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo("Jane");
        assertThat(result.getLastName()).isEqualTo("Smith");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should update password successfully")
    void updatePassword_Success() {
        UpdatePasswordRequest request = UpdatePasswordRequest.builder()
                .currentPassword("password123")
                .newPassword("newPassword123")
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(passwordEncoder.encode("newPassword123")).thenReturn("newEncodedPassword");

        userService.updatePassword(userId, request);

        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when current password is incorrect")
    void updatePassword_WrongCurrentPassword() {
        UpdatePasswordRequest request = UpdatePasswordRequest.builder()
                .currentPassword("wrongPassword")
                .newPassword("newPassword123")
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThatThrownBy(() -> userService.updatePassword(userId, request))
                .isInstanceOf(InvalidRequestException.class);
    }
}
