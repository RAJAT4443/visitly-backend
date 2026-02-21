package com.visitly.backend.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.queues.user-registered}")
    private String userRegisteredQueue;

    @Value("${rabbitmq.queues.user-loggedin}")
    private String userLoggedInQueue;

    @Bean
    public Queue userRegisteredQueue() {
        // durable=true so queue survives RabbitMQ restart
        return new Queue(userRegisteredQueue, true);
    }

    @Bean
    public Queue userLoggedInQueue() {
        return new Queue(userLoggedInQueue, true);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
