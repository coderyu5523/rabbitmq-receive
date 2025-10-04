package com.example.receive;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${app.rabbit.queue}")
    private String queueName;

    @Bean
    public Queue fileQueue() {
        // 동일 큐 선언(존재해도 문제 없음)
        return QueueBuilder.durable(queueName).build();
    }
}
