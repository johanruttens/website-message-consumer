# SpringBootConsumer-1

A Spring Boot RabbitMQ consumer that listens for website messages, logs them to stdout, and opens URLs using curl.

## Overview

This application consumes messages from RabbitMQ queue `SimpleQueue-1` and processes them by:
1. Logging the received website information to standard output
2. Executing curl commands to fetch the website content

### Features

- RabbitMQ message consumer with JSON deserialization
- Automatic message acknowledgment with retry mechanism
- Logs messages to standard output
- Opens URLs using curl command
- Comprehensive error handling and logging
- Configurable retry policy (3 attempts with exponential backoff)

## Prerequisites

1. **Java 21** or higher
2. **Maven 3.6+**
3. **RabbitMQ** running on `localhost:5672`
   - Queue: `SimpleQueue-1` (should already exist)
   - Credentials: `admin` / `admin123`
4. **curl** command-line tool (usually pre-installed on macOS/Linux)

## Quick Start

### 1. Ensure RabbitMQ is Running

If you have the RabbitMQ-Docker-1 project set up:

```bash
cd /Users/johanruttens/Repositories/RabbitMQ-Docker-1
make start
```

Or using Docker Compose directly:

```bash
cd /Users/johanruttens/Repositories/RabbitMQ-Docker-1
docker compose up -d
```

### 2. Build and Run the Consumer

```bash
cd /Users/johanruttens/Repositories/SpringBootConsumer-1

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start and begin listening for messages on `SimpleQueue-1`.

### 3. Send Test Messages

Use the SpringBootProducer-1 application to send messages:

```bash
# In another terminal, send a test message
curl -X POST http://localhost:8080/api/websites \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Google",
    "url": "https://www.google.com"
  }'
```

### 4. Observe Consumer Output

You should see output like this in the consumer terminal:

```
========================================
Received website message from RabbitMQ:
  Name: Google
  URL:  https://www.google.com
========================================
Opening URL with curl: https://www.google.com
Successfully opened URL with curl: https://www.google.com
Successfully processed message for: Google
```

## How It Works

### Message Flow

1. **SpringBootProducer-1** sends a website message to RabbitMQ
   - Message is published to `SimpleExchange-1`
   - Routed to `SimpleQueue-1` via routing key `simple.routing.key`

2. **SpringBootConsumer-1** receives the message
   - `@RabbitListener` automatically consumes from `SimpleQueue-1`
   - Message is deserialized from JSON to `WebsiteMessage` object
   - Message is logged to stdout
   - URL is opened using curl command

3. **Message Acknowledgment**
   - Auto-acknowledgment mode (configured in `application.yml`)
   - Message is acknowledged after successful processing
   - Failed messages are retried (up to 3 times)

### Retry Mechanism

The consumer is configured with automatic retry:

- **Max attempts**: 3
- **Initial interval**: 3000ms (3 seconds)
- **Multiplier**: 2 (exponential backoff)
- **Intervals**: 3s → 6s → 12s

If a message fails after 3 attempts, it's moved to a dead letter queue (if configured) or discarded.

## Configuration

### application.yml

```yaml
spring:
  application:
    name: springboot-consumer-1

  rabbitmq:
    host: localhost
    port: 5672
    username: admin
    password: admin123
    virtual-host: /

    connection-timeout: 10000
    requested-heartbeat: 60

    listener:
      simple:
        acknowledge-mode: auto
        prefetch: 1
        default-requeue-rejected: false
        retry:
          enabled: true
          initial-interval: 3000
          max-attempts: 3
          multiplier: 2

rabbitmq:
  queue:
    name: SimpleQueue-1
```

### Custom Configuration

To use different RabbitMQ settings, create `src/main/resources/application-local.yml`:

```yaml
spring:
  rabbitmq:
    host: your-rabbitmq-host
    port: 5672
    username: your-username
    password: your-password

rabbitmq:
  queue:
    name: YourQueue
```

Then run with:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

## Project Structure

```
SpringBootConsumer-1/
├── src/
│   ├── main/
│   │   ├── java/com/example/consumer/
│   │   │   ├── config/
│   │   │   │   └── RabbitMQConfig.java          # RabbitMQ configuration
│   │   │   ├── model/
│   │   │   │   └── WebsiteMessage.java          # Website message DTO
│   │   │   ├── service/
│   │   │   │   ├── WebsiteMessageConsumer.java  # RabbitMQ listener
│   │   │   │   └── UrlOpenerService.java        # Curl execution service
│   │   │   └── ConsumerApplication.java         # Main application
│   │   └── resources/
│   │       └── application.yml                  # Application configuration
│   └── test/
│       └── java/com/example/consumer/           # Tests (to be added)
├── pom.xml                                      # Maven dependencies
├── .gitignore                                   # Git ignore rules
└── README.md                                    # This file
```

## Components

### WebsiteMessage.java

Data Transfer Object (DTO) representing a website message:

```java
public class WebsiteMessage {
    private String name;  // Website name (e.g., "Google")
    private String url;   // Website URL (e.g., "https://www.google.com")
}
```

### WebsiteMessageConsumer.java

RabbitMQ listener that:
- Listens on `SimpleQueue-1` using `@RabbitListener`
- Automatically deserializes JSON messages
- Logs messages to stdout
- Calls `UrlOpenerService` to open URLs

### UrlOpenerService.java

Service that executes curl commands:
- Uses `ProcessBuilder` to run curl
- Captures and logs curl output
- Implements timeout mechanism (10 seconds)
- Handles errors gracefully

### RabbitMQConfig.java

Configuration for:
- JSON message converter (`Jackson2JsonMessageConverter`)
- Listener container factory with JSON support

## Testing

### End-to-End Test

1. **Start RabbitMQ**:
   ```bash
   cd /Users/johanruttens/Repositories/RabbitMQ-Docker-1
   docker compose up -d
   ```

2. **Start Consumer** (Terminal 1):
   ```bash
   cd /Users/johanruttens/Repositories/SpringBootConsumer-1
   mvn spring-boot:run
   ```

3. **Start Producer** (Terminal 2):
   ```bash
   cd /Users/johanruttens/Repositories/SpringBootProducer-1
   mvn spring-boot:run
   ```

4. **Send Messages** (Terminal 3):
   ```bash
   # Send Google message
   curl -X POST http://localhost:8080/api/websites \
     -H "Content-Type: application/json" \
     -d '{"name": "Google", "url": "https://www.google.com"}'

   # Send GitHub message
   curl -X POST http://localhost:8080/api/websites \
     -H "Content-Type: application/json" \
     -d '{"name": "GitHub", "url": "https://www.github.com"}'
   ```

5. **Observe Consumer Output** (Terminal 1):
   You should see messages being consumed and URLs being opened with curl.

### Verify Messages in RabbitMQ

Using RabbitMQ Management UI:

1. Open http://localhost:15672
2. Login with `admin` / `admin123`
3. Go to **Queues** tab
4. Click on `SimpleQueue-1`
5. View message count and rate

## Logging

The application provides detailed logging:

- **INFO level**: Message received, URL opened successfully
- **DEBUG level**: Curl output (first 20 lines)
- **ERROR level**: Connection failures, curl errors, processing failures

### Log Output Example

```
2025-11-18 10:30:15 [main] INFO  c.e.consumer.ConsumerApplication - Starting SpringBootConsumer-1 application...
2025-11-18 10:30:16 [main] INFO  o.s.a.r.c.CachingConnectionFactory - Created new connection: rabbitConnectionFactory#123
2025-11-18 10:30:16 [main] INFO  c.e.consumer.ConsumerApplication - Listening for messages on queue: SimpleQueue-1
2025-11-18 10:30:25 [consumer-1] INFO  c.e.c.s.WebsiteMessageConsumer - ========================================
2025-11-18 10:30:25 [consumer-1] INFO  c.e.c.s.WebsiteMessageConsumer - Received website message from RabbitMQ:
2025-11-18 10:30:25 [consumer-1] INFO  c.e.c.s.WebsiteMessageConsumer -   Name: Google
2025-11-18 10:30:25 [consumer-1] INFO  c.e.c.s.WebsiteMessageConsumer -   URL:  https://www.google.com
2025-11-18 10:30:25 [consumer-1] INFO  c.e.c.s.WebsiteMessageConsumer - ========================================
2025-11-18 10:30:25 [consumer-1] INFO  c.e.c.s.WebsiteMessageConsumer - Opening URL with curl: https://www.google.com
2025-11-18 10:30:26 [consumer-1] INFO  c.e.c.s.UrlOpenerService - Successfully opened URL with curl: https://www.google.com
2025-11-18 10:30:26 [consumer-1] INFO  c.e.c.s.WebsiteMessageConsumer - Successfully processed message for: Google
```

## Troubleshooting

### Consumer won't start

**Error:** `Connection refused to localhost:5672`

**Solution:** Ensure RabbitMQ is running:
```bash
docker compose ps  # Check if rabbitmq-simple is running
docker compose logs rabbitmq  # Check logs
```

### No messages being consumed

**Check:**
1. Producer is running and sending messages
2. Queue `SimpleQueue-1` exists in RabbitMQ
3. Messages are in the queue (check Management UI)
4. Consumer is connected to RabbitMQ (check logs)

### Curl errors

**Error:** `Curl is not available on this system`

**Solution:** Install curl:
- macOS: `brew install curl` (usually pre-installed)
- Ubuntu/Debian: `sudo apt-get install curl`
- CentOS/RHEL: `sudo yum install curl`

**Error:** `Curl command timed out`

**Solution:**
- Check internet connectivity
- Verify URL is accessible
- Increase timeout in `UrlOpenerService.java`

### Messages being redelivered repeatedly

**Cause:** Consumer is throwing exceptions and retrying

**Solution:**
1. Check consumer logs for error messages
2. Fix the underlying issue (e.g., invalid URL)
3. Consider implementing dead letter queue for failed messages

## Building for Production

```bash
# Build JAR file
mvn clean package

# Run the JAR
java -jar target/springboot-consumer-1-1.0.0.jar
```

## Dependencies

Key dependencies (see `pom.xml` for full list):

- **Spring Boot 3.2.0**
- **spring-boot-starter** - Basic Spring Boot application
- **spring-boot-starter-amqp** - RabbitMQ integration
- **jackson-databind** - JSON deserialization

## Related Projects

- **RabbitMQ-Docker-1**: RabbitMQ setup with pre-configured exchange and queue
  - Location: `/Users/johanruttens/Repositories/RabbitMQ-Docker-1`

- **SpringBootProducer-1**: REST API for publishing website messages to RabbitMQ
  - Location: `/Users/johanruttens/Repositories/SpringBootProducer-1`

## Next Steps

- Add unit tests for consumer and services
- Implement dead letter queue for failed messages
- Add message persistence and durability
- Add metrics and monitoring (e.g., Micrometer)
- Add health check endpoint
- Implement graceful shutdown

## License

This is a demo/learning project.
