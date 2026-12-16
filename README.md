# AI-Powered Banking & Fraud Intelligence Platform

A demonstration system built with Java 21, Spring Boot, PostgreSQL, Kafka, Spring AI, RAG, MCP and AWS.

> Fraud rules and generated data in this repository are for demonstration and learning only. This is not a production banking fraud model.

## Initial architecture

- `transaction-service` — accepts and persists transactions; later publishes `transaction.created`.
- `fraud-detection-service` — later consumes transaction events, evaluates configured rules and creates alerts.
- `ai-investigation-service` — later explains alerts with an LLM, retrieves policy passages with RAG and exposes approved MCP tools.

The first milestone deliberately creates three deployable Spring Boot applications with independent ports. We will add persistence, Kafka and AI dependencies when implementing those phases, rather than front-loading every dependency.

## Prerequisites

- JDK 21
- Maven 3.9.16 or newer Maven 3.x (Maven 3.10.3 is current at project setup)
- Git
- IDE: IntelliJ IDEA recommended

Check:
```bash
java -version
mvn -version
git --version
```

## Build all modules

From the repository root:
```bash
mvn clean verify
```

## Run each service

In separate terminals:
```bash
mvn -pl transaction-service spring-boot:run
mvn -pl fraud-detection-service spring-boot:run
mvn -pl ai-investigation-service spring-boot:run
```

Ports:
- Transaction Service: http://localhost:8081
- Fraud Detection Service: http://localhost:8082
- AI Investigation Service: http://localhost:8083

Health endpoints:
- http://localhost:8081/actuator/health
- http://localhost:8082/actuator/health
- http://localhost:8083/actuator/health

## Repository principles

- Each service owns its data and business logic.
- Do not share JPA entities between services.
- Share contracts only when there is a clear versioning and ownership strategy.
- Use REST for request/response interactions and Kafka for asynchronous domain events.
- Treat event delivery as at-least-once and make consumers idempotent.
- Keep secrets outside source control.
