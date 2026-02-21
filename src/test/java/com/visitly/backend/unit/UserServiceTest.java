package com.visitly.backend.unit;

import com.visitly.backend.dto.request.RegisterRequest;
import com.visitly.backend.dto.response.UserResponse;
import com.visitly.backend.entity.Role;
import com.visitly.backend.entity.User;
import com.visitly.backend.exception.DuplicateEmailException;
import com.visitly.backend.exception.ResourceNotFoundException;
import com.visitly.backend.mapper.UserMapper;
import com.visitly.backend.repository.RoleRepository;
import com.visitly.backend.repository.UserRepository;
import com.visitly.backend.service.EventPublisherService;
import com.visitly.backend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private UserMapper userMapper;
    @Mock
    private EventPublisherService eventPublisherService;

    @InjectMocks
    private UserService userService;

    private RegisterRequest registerRequest;
    private Role userRole;
    private User savedUser;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("testuser");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password123");

        userRole = Role.builder().id(1L).name("USER").build();

        savedUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .passwordHash("hashed")
                .roles(Set.of(userRole))
                .build();

        userResponse = UserResponse.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .roles(Set.of("USER"))
                .build();
    }

    @Test
    @DisplayName("register: should save user and return UserResponse on success")
    void register_success_shouldReturnUserResponse() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(userMapper.toUserResponse(any(User.class))).thenReturn(userResponse);

        UserResponse result = userService.register(registerRequest);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("test@example.com");
        assertThat(result.getRoles()).contains("USER");
        verify(userRepository).save(any(User.class));
        verify(eventPublisherService).publishUserRegistered(any());
    }

    @Test
    @DisplayName("register: should throw DuplicateEmailException if email already exists")
    void register_duplicateEmail_shouldThrowException() {
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(registerRequest))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("test@example.com");

        verify(userRepository, never()).save(any());
        verify(eventPublisherService, never()).publishUserRegistered(any());
    }

    @Test
    @DisplayName("assignRoles: should assign valid roles to a user")
    void assignRoles_success_shouldReturnUpdatedUserResponse() {
        Role adminRole = Role.builder().id(2L).name("ADMIN").build();
        List<String> roleNames = List.of("ADMIN");

        when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser));
        when(roleRepository.findByNameIn(roleNames)).thenReturn(List.of(adminRole));
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(userMapper.toUserResponse(any(User.class))).thenReturn(userResponse);

        UserResponse result = userService.assignRoles(1L, roleNames);

        assertThat(result).isNotNull();
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("assignRoles: should throw ResourceNotFoundException for unknown userId")
    void assignRoles_userNotFound_shouldThrowException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.assignRoles(99L, List.of("ADMIN")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("assignRoles: should throw ResourceNotFoundException for unknown role names")
    void assignRoles_roleNotFound_shouldThrowException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser));
        when(roleRepository.findByNameIn(List.of("NONEXISTENT"))).thenReturn(List.of());

        assertThatThrownBy(() -> userService.assignRoles(1L, List.of("NONEXISTENT")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("NONEXISTENT");
    }
}
