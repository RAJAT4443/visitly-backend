package com.visitly.backend.service;

import com.visitly.backend.dto.response.AdminStatsResponse;
import com.visitly.backend.entity.User;
import com.visitly.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public AdminStatsResponse getStats() {
        log.info("Fetching admin stats");

        long totalUsers = userRepository.count();

        Map<Long, LocalDateTime> lastLoginTimes = userRepository.findAll().stream()
                .filter(user -> user.getLastLoginAt() != null)
                .collect(Collectors.toMap(User::getId, User::getLastLoginAt));

        log.info("Admin stats: totalUsers={}", totalUsers);

        return AdminStatsResponse.builder()
                .totalUsers(totalUsers)
                .lastLoginTimes(lastLoginTimes)
                .build();
    }
}
