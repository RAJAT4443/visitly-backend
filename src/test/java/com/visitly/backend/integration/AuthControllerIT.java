package com.visitly.backend.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.visitly.backend.dto.request.LoginRequest;
import com.visitly.backend.dto.request.RegisterRequest;
import com.visitly.backend.entity.Role;
import com.visitly.backend.entity.User;
import com.visitly.backend.repository.RoleRepository;
import com.visitly.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIT {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        roleRepository.deleteAll();

        // Seed required roles
        Role userRole = roleRepository.save(Role.builder().name("USER").build());
        roleRepository.save(Role.builder().name("ADMIN").build());
    }

    // ==================== Register ====================

    @Test
    @DisplayName("POST /api/users/register: 201 on success")
    void register_validRequest_returns201() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("john");
        request.setEmail("john@example.com");
        request.setPassword("secret123");

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.roles", hasItem("USER")))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("POST /api/users/register: 409 on duplicate email")
    void register_duplicateEmail_returns409() throws Exception {
        Role userRole = roleRepository.findByName("USER").orElseThrow();
        userRepository.save(User.builder()
                .username("existing")
                .email("dup@example.com")
                .passwordHash(passwordEncoder.encode("pass"))
                .roles(new HashSet<>(Set.of(userRole)))
                .build());

        RegisterRequest request = new RegisterRequest();
        request.setUsername("another");
        request.setEmail("dup@example.com");
        request.setPassword("secret123");

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_EMAIL"));
    }

    @Test
    @DisplayName("POST /api/users/register: 400 on missing required fields")
    void register_missingFields_returns400() throws Exception {
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    // ==================== Login ====================

    @Test
    @DisplayName("POST /api/users/login: 200 with token on success")
    void login_validCredentials_returns200WithToken() throws Exception {
        Role userRole = roleRepository.findByName("USER").orElseThrow();
        userRepository.save(User.builder()
                .username("loginuser")
                .email("login@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .roles(new HashSet<>(Set.of(userRole)))
                .build());

        LoginRequest request = new LoginRequest();
        request.setEmail("login@example.com");
        request.setPassword("password123");

        mockMvc.perform(post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.type").value("Bearer"));
    }

    @Test
    @DisplayName("POST /api/users/login: 401 on wrong password")
    void login_wrongPassword_returns401() throws Exception {
        Role userRole = roleRepository.findByName("USER").orElseThrow();
        userRepository.save(User.builder()
                .username("loginuser2")
                .email("login2@example.com")
                .passwordHash(passwordEncoder.encode("correctPassword"))
                .roles(new HashSet<>(Set.of(userRole)))
                .build());

        LoginRequest request = new LoginRequest();
        request.setEmail("login2@example.com");
        request.setPassword("wrongPassword");

        mockMvc.perform(post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    // ==================== GET /me ====================

    @Test
    @DisplayName("GET /api/users/me: 200 with profile when authenticated")
    void getMe_withValidToken_returns200() throws Exception {
        // First register and login to get a token
        RegisterRequest regRequest = new RegisterRequest();
        regRequest.setUsername("meuser");
        regRequest.setEmail("me@example.com");
        regRequest.setPassword("password123");

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(regRequest)));

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("me@example.com");
        loginRequest.setPassword("password123");

        MvcResult loginResult = mockMvc.perform(post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andReturn();

        String token = objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .get("token").asText();

        mockMvc.perform(get("/api/users/me")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("me@example.com"))
                .andExpect(jsonPath("$.roles").isArray());
    }

    @Test
    @DisplayName("GET /api/users/me: 401 without token")
    void getMe_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());
    }
}
