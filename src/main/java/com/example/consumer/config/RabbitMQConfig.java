package com.example.consumer.config;

import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQConfig - Configuration for RabbitMQ message consumer.
 *
 * This configuration:
 * 1. Sets up JSON message converter for deserializing messages
 * 2. Configures listener container factory with JSON converter
 *
 * Note: We don't need to declare the queue here because it already exists
 * in RabbitMQ (pre-configured via definitions.json).
 */
@Configuration
public class RabbitMQConfig {

    /**
     * JSON Message Converter for deserializing messages from RabbitMQ.
     *
     * @return Jackson2JsonMessageConverter instance
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * Rabbit Listener Container Factory with JSON converter.
     *
     * @param connectionFactory RabbitMQ connection factory
     * @return Configured SimpleRabbitListenerContainerFactory
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        return factory;
    }
}
