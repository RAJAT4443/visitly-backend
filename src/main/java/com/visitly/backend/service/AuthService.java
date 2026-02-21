package com.visitly.backend.service;

import com.visitly.backend.dto.request.LoginRequest;
import com.visitly.backend.dto.response.AuthResponse;
import com.visitly.backend.entity.User;
import com.visitly.backend.exception.InvalidCredentialsException;
import com.visitly.backend.repository.UserRepository;
import com.visitly.backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EventPublisherService eventPublisherService;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for email={}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login failed - user not found: {}", request.getEmail());
                    return new InvalidCredentialsException();
                });

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Login failed - wrong password for email={}", request.getEmail());
            throw new InvalidCredentialsException();
        }

        // Update last login timestamp
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtUtil.generateToken(user);
        log.info("Login successful for userId={}", user.getId());

        // Publish event (failure does not affect login response)
        eventPublisherService.publishUserLoggedIn(
                UserLoggedInEvent.builder()
                        .userId(user.getId())
                        .email(user.getEmail())
                        .build());

        return AuthResponse.builder()
                .token(token)
                .build();
    }
}
