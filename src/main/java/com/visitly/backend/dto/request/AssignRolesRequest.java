package com.visitly.backend.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AssignRolesRequest {

    @NotEmpty(message = "At least one role name must be provided")
    private List<String> roleNames;
}
