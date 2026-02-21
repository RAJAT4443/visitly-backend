package com.visitly.backend.service;

import com.visitly.backend.dto.request.CreateRoleRequest;
import com.visitly.backend.entity.Role;
import com.visitly.backend.exception.DuplicateRoleException;
import com.visitly.backend.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoleService {

    private final RoleRepository roleRepository;

    @Transactional
    public Role createRole(CreateRoleRequest request) {
        log.info("Creating role: {}", request.getName());

        if (roleRepository.existsByName(request.getName())) {
            log.warn("Role creation failed - role already exists: {}", request.getName());
            throw new DuplicateRoleException(request.getName());
        }

        Role role = Role.builder()
                .name(request.getName())
                .build();

        role = roleRepository.save(role);
        log.info("Role created: id={}, name={}", role.getId(), role.getName());
        return role;
    }
}
