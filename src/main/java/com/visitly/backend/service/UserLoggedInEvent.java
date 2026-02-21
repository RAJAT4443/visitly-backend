package com.visitly.backend.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoggedInEvent {
    private Long userId;
    private String email;
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
