# Payment Processing Platform


# System Overview

This is a distributed payment processing system built with Spring Boot and Kafka.

It exposes a REST API to receive orders, stores them in PostgreSQL, and triggers an event-driven flow across microservices.

## Flow

1. **Order Service** receives a `POST /orders` request, saves the order in the database, and publishes an `order.created` event to Kafka.
2. **Payment Service** listens to `order.created`, simulates payment processing (success/failure), updates the order status, and publishes a `payment.completed` event.
3. **Notification Service** listens to `payment.completed` and sends a simulated notification.

## Technologies

- **Spring Boot** — application framework
- **PostgreSQL** — database
- **Kafka** — event-driven communication
- **Docker** — containerization
- **AWS** — cloud deployment (conceptual)

## Architecture

The system uses a layered architecture:

- REST API layer (Controllers)
- Business logic layer (Services)
- Persistence layer (Repositories)
- Event layer (Producers / Consumers)

## Why Spring Boot

Spring Boot simplifies configuration and dependency management, making it easier to build and test microservices. It provides seamless integration with JPA, Kafka, and the web layer.

## Why Kafka

Kafka enables asynchronous communication between services, allowing them to scale independently and remain decoupled.
