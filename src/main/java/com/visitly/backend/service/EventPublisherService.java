package com.visitly.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventPublisherService {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.queues.user-registered}")
    private String userRegisteredQueue;

    @Value("${rabbitmq.queues.user-loggedin}")
    private String userLoggedInQueue;

    public void publishUserRegistered(UserRegisteredEvent event) {
        try {
            rabbitTemplate.convertAndSend(userRegisteredQueue, event);
            log.info("Published UserRegisteredEvent for userId={}", event.getUserId());
        } catch (Exception e) {
            // Publishing failure must not affect the API response
            log.error("Failed to publish UserRegisteredEvent for userId={}: {}", event.getUserId(), e.getMessage());
        }
    }

    public void publishUserLoggedIn(UserLoggedInEvent event) {
        try {
            rabbitTemplate.convertAndSend(userLoggedInQueue, event);
            log.info("Published UserLoggedInEvent for userId={}", event.getUserId());
        } catch (Exception e) {
            log.error("Failed to publish UserLoggedInEvent for userId={}: {}", event.getUserId(), e.getMessage());
        }
    }
}
