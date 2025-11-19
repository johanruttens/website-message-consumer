.PHONY: help build run clean install test check-rabbitmq

help:
	@echo "SpringBootConsumer-1 - RabbitMQ Consumer Application"
	@echo ""
	@echo "Available targets:"
	@echo "  make build           - Build the project"
	@echo "  make run             - Run the consumer application"
	@echo "  make clean           - Clean build artifacts"
	@echo "  make install         - Clean and build the project"
	@echo "  make test            - Run tests"
	@echo "  make check-rabbitmq  - Check if RabbitMQ is running"
	@echo "  make help            - Show this help message"

build:
	@echo "Building SpringBootConsumer-1..."
	mvn compile

run:
	@echo "Running SpringBootConsumer-1..."
	@echo "Listening for messages on queue: SimpleQueue-1"
	mvn spring-boot:run

clean:
	@echo "Cleaning build artifacts..."
	mvn clean

install:
	@echo "Installing SpringBootConsumer-1..."
	mvn clean install

test:
	@echo "Running tests..."
	mvn test

check-rabbitmq:
	@echo "Checking RabbitMQ status..."
	@docker ps | grep rabbitmq || echo "RabbitMQ is not running!"
	@echo ""
	@echo "To start RabbitMQ:"
	@echo "  cd /Users/johanruttens/Repositories/RabbitMQ-Docker-1"
	@echo "  make start"
