package com.visitly.backend.unit;

import com.visitly.backend.entity.Role;
import com.visitly.backend.entity.User;
import com.visitly.backend.security.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    private static final String TEST_SECRET = "dGVzdC1qd3Qtc2VjcmV0LWtleS1mb3ItdGVzdGluZy1wdXJwb3Nlcy1vbmx5LW11c3QtYmUtbG9uZw==";

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtUtil, "jwtExpirationMs", 3600000L);
    }

    private User buildTestUser() {
        Role role = Role.builder().id(1L).name("USER").build();
        return User.builder()
                .id(10L)
                .username("testuser")
                .email("test@example.com")
                .passwordHash("irrelevant")
                .roles(Set.of(role))
                .build();
    }

    @Test
    @DisplayName("generateToken: should return a non-null, non-blank token")
    void generateToken_shouldReturnNonBlankToken() {
        User user = buildTestUser();
        String token = jwtUtil.generateToken(user);
        assertThat(token).isNotBlank();
    }

    @Test
    @DisplayName("generateToken: token should contain correct email claim")
    void generateToken_shouldContainEmailClaim() {
        User user = buildTestUser();
        String token = jwtUtil.generateToken(user);

        String email = jwtUtil.extractEmail(token);
        assertThat(email).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("generateToken: subject (sub) should be the user ID as string")
    void generateToken_subjectShouldBeUserId() {
        User user = buildTestUser();
        String token = jwtUtil.generateToken(user);

        Claims claims = jwtUtil.extractClaims(token);
        assertThat(claims.getSubject()).isEqualTo("10");
    }

    @Test
    @DisplayName("generateToken: token should contain roles claim")
    void generateToken_shouldContainRolesClaim() {
        User user = buildTestUser();
        String token = jwtUtil.generateToken(user);

        Claims claims = jwtUtil.extractClaims(token);
        assertThat(claims.get("roles")).isNotNull();
    }

    @Test
    @DisplayName("isTokenValid: valid token should return true")
    void isTokenValid_validToken_shouldReturnTrue() {
        User user = buildTestUser();
        String token = jwtUtil.generateToken(user);
        assertThat(jwtUtil.isTokenValid(token)).isTrue();
    }

    @Test
    @DisplayName("isTokenValid: expired token should return false")
    void isTokenValid_expiredToken_shouldReturnFalse() {
        JwtUtil expiredJwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(expiredJwtUtil, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(expiredJwtUtil, "jwtExpirationMs", 1L); // 1ms expiry

        String token = expiredJwtUtil.generateToken(buildTestUser());

        // Small sleep so token expires
        try {
            Thread.sleep(10);
        } catch (InterruptedException ignored) {
        }

        assertThat(expiredJwtUtil.isTokenValid(token)).isFalse();
    }

    @Test
    @DisplayName("isTokenValid: malformed token should return false")
    void isTokenValid_malformedToken_shouldReturnFalse() {
        assertThat(jwtUtil.isTokenValid("this.is.not.a.jwt")).isFalse();
    }

    @Test
    @DisplayName("isTokenValid: null/empty token should return false")
    void isTokenValid_emptyToken_shouldReturnFalse() {
        assertThat(jwtUtil.isTokenValid("")).isFalse();
    }
}
