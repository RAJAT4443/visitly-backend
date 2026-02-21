package com.visitly.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRoleRequest {

    @NotBlank(message = "Role name is required")
    @Pattern(regexp = "^[A-Z_]{2,50}$", message = "Role name must be uppercase letters and underscores only (e.g. ADMIN, SUPER_USER)")
    private String name;
}
