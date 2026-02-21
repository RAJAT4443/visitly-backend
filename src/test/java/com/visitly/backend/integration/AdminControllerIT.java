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

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminControllerIT {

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

    private String userToken;
    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role userRole = roleRepository.save(Role.builder().name("USER").build());
        Role adminRole = roleRepository.save(Role.builder().name("ADMIN").build());

        // Create a regular user
        userRepository.save(User.builder()
                .username("regularuser")
                .email("user@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .roles(new HashSet<>(Set.of(userRole)))
                .build());

        // Create an admin user
        userRepository.save(User.builder()
                .username("adminuser")
                .email("admin@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .roles(new HashSet<>(Set.of(userRole, adminRole)))
                .build());

        userToken = loginAndGetToken("user@example.com", "password123");
        adminToken = loginAndGetToken("admin@example.com", "password123");
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail(email);
        request.setPassword(password);

        MvcResult result = mockMvc.perform(post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("token").asText();
    }

    // ==================== GET /admin/stats ====================

    @Test
    @DisplayName("GET /api/admin/stats: 401 without token")
    void getStats_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/admin/stats"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/admin/stats: 403 with USER role token")
    void getStats_withUserToken_returns403() throws Exception {
        mockMvc.perform(get("/api/admin/stats")
                .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/admin/stats: 200 with ADMIN role token")
    void getStats_withAdminToken_returns200() throws Exception {
        mockMvc.perform(get("/api/admin/stats")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").isNumber());
    }

    // ==================== POST /api/roles ====================

    @Test
    @DisplayName("POST /api/roles: 403 with USER role token")
    void createRole_withUserToken_returns403() throws Exception {
        mockMvc.perform(post("/api/roles")
                .header("Authorization", "Bearer " + userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"MANAGER\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/roles: 201 with ADMIN role token")
    void createRole_withAdminToken_returns201() throws Exception {
        mockMvc.perform(post("/api/roles")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"MANAGER\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("MANAGER"));
    }

    // ==================== POST /api/users/{userId}/roles ====================

    @Test
    @DisplayName("POST /api/users/{userId}/roles: 403 with USER role token")
    void assignRoles_withUserToken_returns403() throws Exception {
        Long userId = userRepository.findByEmail("user@example.com").orElseThrow().getId();

        mockMvc.perform(post("/api/users/" + userId + "/roles")
                .header("Authorization", "Bearer " + userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"roleNames\": [\"ADMIN\"]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/users/{userId}/roles: 200 with ADMIN role token")
    void assignRoles_withAdminToken_returns200() throws Exception {
        Long userId = userRepository.findByEmail("user@example.com").orElseThrow().getId();

        mockMvc.perform(post("/api/users/" + userId + "/roles")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"roleNames\": [\"ADMIN\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles").isArray())
                .andExpect(jsonPath("$.roles", hasItems("USER", "ADMIN")));
    }
}
