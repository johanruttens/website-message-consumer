package com.example.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ConsumerApplication - Main entry point for the RabbitMQ Consumer application.
 *
 * This Spring Boot application:
 * 1. Connects to RabbitMQ (localhost:5672)
 * 2. Listens for messages on the SimpleQueue-1 queue
 * 3. Logs received website messages to standard output
 * 4. Opens URLs using curl command
 *
 * Configuration is loaded from application.yml
 *
 * To run:
 * mvn spring-boot:run
 */
@SpringBootApplication
public class ConsumerApplication {

    private static final Logger logger = LoggerFactory.getLogger(ConsumerApplication.class);

    public static void main(String[] args) {
        logger.info("Starting SpringBootConsumer-1 application...");
        SpringApplication.run(ConsumerApplication.class, args);
        logger.info("SpringBootConsumer-1 application started successfully");
        logger.info("Listening for messages on queue: SimpleQueue-1");
    }
}
