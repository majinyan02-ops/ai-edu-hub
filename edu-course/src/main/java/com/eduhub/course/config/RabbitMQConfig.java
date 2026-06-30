package com.eduhub.course.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "course.change.exchange";
    public static final String QUEUE_NAME = "course.change.queue";
    public static final String ROUTING_KEY = "course.change";

    @Bean
    public DirectExchange courseChangeExchange() {
        return new DirectExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue courseChangeQueue() {
        return new Queue(QUEUE_NAME, true);
    }

    @Bean
    public Binding courseChangeBinding(Queue courseChangeQueue, DirectExchange courseChangeExchange) {
        return BindingBuilder.bind(courseChangeQueue).to(courseChangeExchange).with(ROUTING_KEY);
    }
}
