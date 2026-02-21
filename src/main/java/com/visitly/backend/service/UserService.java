package com.visitly.backend.service;

import com.visitly.backend.dto.request.RegisterRequest;
import com.visitly.backend.dto.response.UserResponse;
import com.visitly.backend.entity.Role;
import com.visitly.backend.entity.User;
import com.visitly.backend.exception.DuplicateEmailException;
import com.visitly.backend.exception.ResourceNotFoundException;
import com.visitly.backend.mapper.UserMapper;
import com.visitly.backend.repository.RoleRepository;
import com.visitly.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final EventPublisherService eventPublisherService;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        log.info("Attempting to register new user with email={}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed - email already exists: {}", request.getEmail());
            throw new DuplicateEmailException(request.getEmail());
        }

        // Assign default USER role to every new user
        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Default role USER not found. Ensure data.sql has seeded the roles."));

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .roles(new HashSet<>(Set.of(userRole)))
                .build();

        user = userRepository.save(user);
        log.info("User registered successfully: userId={}, email={}", user.getId(), user.getEmail());

        // Publish event asynchronously (failure does not affect response)
        eventPublisherService.publishUserRegistered(
                UserRegisteredEvent.builder()
                        .userId(user.getId())
                        .email(user.getEmail())
                        .username(user.getUsername())
                        .build());

        return userMapper.toUserResponse(user);
    }

    @Cacheable(value = "userProfile", key = "#email")
    @Transactional(readOnly = true)
    public UserResponse getUserProfile(String email) {
        log.debug("Fetching profile for email={}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return userMapper.toUserResponse(user);
    }

    @Transactional
    public UserResponse assignRoles(Long userId, List<String> roleNames) {
        log.info("Assigning roles {} to userId={}", roleNames, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        List<Role> roles = roleRepository.findByNameIn(roleNames);

        if (roles.size() != roleNames.size()) {
            List<String> foundNames = roles.stream().map(Role::getName).toList();
            List<String> missingRoles = roleNames.stream()
                    .filter(name -> !foundNames.contains(name))
                    .toList();
            log.warn("Some roles not found: {}", missingRoles);
            throw new ResourceNotFoundException("Roles not found: " + missingRoles);
        }

        user.getRoles().addAll(roles);
        user = userRepository.save(user);

        log.info("Roles {} assigned to userId={}", roleNames, userId);
        return userMapper.toUserResponse(user);
    }
}
