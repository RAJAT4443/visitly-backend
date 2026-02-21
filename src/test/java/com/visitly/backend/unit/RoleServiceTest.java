package com.visitly.backend.unit;

import com.visitly.backend.dto.request.CreateRoleRequest;
import com.visitly.backend.entity.Role;
import com.visitly.backend.exception.DuplicateRoleException;
import com.visitly.backend.repository.RoleRepository;
import com.visitly.backend.service.RoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private RoleService roleService;

    private CreateRoleRequest createRoleRequest;
    private Role savedRole;

    @BeforeEach
    void setUp() {
        createRoleRequest = new CreateRoleRequest();
        createRoleRequest.setName("MANAGER");

        savedRole = Role.builder()
                .id(1L)
                .name("MANAGER")
                .build();
    }

    @Test
    @DisplayName("createRole: should save and return role on success")
    void createRole_success_shouldReturnRole() {
        when(roleRepository.existsByName("MANAGER")).thenReturn(false);
        when(roleRepository.save(any(Role.class))).thenReturn(savedRole);

        Role result = roleService.createRole(createRoleRequest);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("MANAGER");
        assertThat(result.getId()).isEqualTo(1L);
        verify(roleRepository).save(any(Role.class));
    }

    @Test
    @DisplayName("createRole: should throw DuplicateRoleException if role name exists")
    void createRole_duplicateName_shouldThrowException() {
        when(roleRepository.existsByName("MANAGER")).thenReturn(true);

        assertThatThrownBy(() -> roleService.createRole(createRoleRequest))
                .isInstanceOf(DuplicateRoleException.class)
                .hasMessageContaining("MANAGER");

        verify(roleRepository, never()).save(any(Role.class));
    }
}
