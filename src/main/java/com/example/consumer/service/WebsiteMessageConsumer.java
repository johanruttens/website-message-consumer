package com.example.consumer.service;

import com.example.consumer.model.WebsiteMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

/**
 * WebsiteMessageConsumer - RabbitMQ message consumer for website messages.
 *
 * This service:
 * 1. Listens to messages from the SimpleQueue-1 queue
 * 2. Logs received messages to standard output
 * 3. Opens the URL from the message using curl
 *
 * The @RabbitListener annotation automatically:
 * - Connects to RabbitMQ using configuration from application.yml
 * - Deserializes JSON messages to WebsiteMessage objects
 * - Handles message acknowledgment
 * - Implements retry logic (configured in application.yml)
 */
@Service
public class WebsiteMessageConsumer {

    private static final Logger logger = LoggerFactory.getLogger(WebsiteMessageConsumer.class);

    private final UrlOpenerService urlOpenerService;

    public WebsiteMessageConsumer(UrlOpenerService urlOpenerService) {
        this.urlOpenerService = urlOpenerService;
    }

    /**
     * Listen for website messages from RabbitMQ queue.
     *
     * This method is invoked automatically when a message arrives in the SimpleQueue-1 queue.
     * The message is automatically deserialized from JSON to WebsiteMessage object.
     *
     * @param message The website message received from RabbitMQ
     */
    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void receiveMessage(WebsiteMessage message) {
        logger.info("========================================");
        logger.info("Received website message from RabbitMQ:");
        logger.info("  Name: {}", message.getName());
        logger.info("  URL:  {}", message.getUrl());
        logger.info("========================================");

        // Log to standard output (as requested)
        System.out.println("========================================");
        System.out.println("Received website message from RabbitMQ:");
        System.out.println("  Name: " + message.getName());
        System.out.println("  URL:  " + message.getUrl());
        System.out.println("========================================");

        // Open the URL using curl
        try {
            logger.info("Opening URL with curl: {}", message.getUrl());
            urlOpenerService.openUrl(message.getUrl());
            logger.info("Successfully processed message for: {}", message.getName());
        } catch (Exception e) {
            logger.error("Error processing message for URL: {}", message.getUrl(), e);
            // Exception will be caught by Spring AMQP retry mechanism
            throw new RuntimeException("Failed to process message", e);
        }
    }
}
