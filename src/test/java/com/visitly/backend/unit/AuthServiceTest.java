package com.visitly.backend.unit;

import com.visitly.backend.dto.request.LoginRequest;
import com.visitly.backend.dto.response.AuthResponse;
import com.visitly.backend.entity.Role;
import com.visitly.backend.entity.User;
import com.visitly.backend.exception.InvalidCredentialsException;
import com.visitly.backend.repository.UserRepository;
import com.visitly.backend.security.JwtUtil;
import com.visitly.backend.service.AuthService;
import com.visitly.backend.service.EventPublisherService;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private EventPublisherService eventPublisherService;

    @InjectMocks
    private AuthService authService;

    private LoginRequest loginRequest;
    private User user;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password123");

        user = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .passwordHash("$2a$10$hashedpassword")
                .roles(Set.of(Role.builder().id(1L).name("USER").build()))
                .build();
    }

    @Test
    @DisplayName("login: should return AuthResponse with token on valid credentials")
    void login_validCredentials_shouldReturnToken() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", user.getPasswordHash())).thenReturn(true);
        when(jwtUtil.generateToken(user)).thenReturn("mocked.jwt.token");
        when(userRepository.save(any(User.class))).thenReturn(user);

        AuthResponse response = authService.login(loginRequest);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("mocked.jwt.token");
        assertThat(response.getType()).isEqualTo("Bearer");
        verify(eventPublisherService).publishUserLoggedIn(any());
    }

    @Test
    @DisplayName("login: should throw InvalidCredentialsException when user not found")
    void login_userNotFound_shouldThrowException() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());
        loginRequest.setEmail("unknown@example.com");

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(eventPublisherService, never()).publishUserLoggedIn(any());
    }

    @Test
    @DisplayName("login: should throw InvalidCredentialsException on wrong password")
    void login_wrongPassword_shouldThrowException() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(jwtUtil, never()).generateToken(any());
        verify(eventPublisherService, never()).publishUserLoggedIn(any());
    }
}
