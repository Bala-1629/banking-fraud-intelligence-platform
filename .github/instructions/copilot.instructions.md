---
applyTo: '**'
---
# Java Backend Development Instructions

## 1. Java and Spring Boot Standards
- Use Java 21 as the default Java version.
- Use Spring Boot for backend application development.
- Follow clean code principles, SOLID principles, and industry best practices.
- Prefer constructor-based dependency injection.
- Keep service interfaces and their implementations separate.
- Use Lombok for DTOs to reduce boilerplate code.
- Follow consistent naming conventions and coding standards.

## 2. Project Structure and Code Organization
- Organize applications into clearly defined packages:
    - controller
    - service
    - service.impl
    - repository
    - entity
    - dto
    - mapper
    - configuration
    - security
    - exception
    - util
    - constants
- Keep entity classes separate from DTOs.
- Organize shared request and response DTOs in a common shared payload directory.
- Use MapStruct to convert between entities and DTOs.
- Keep DTO mapping logic in dedicated mapper classes.
- Place reusable utility methods and constants in dedicated files.
- Maintain clear separation of responsibilities between application layers.

## 3. Database Access and Transaction Management
- Use Spring Data JPA for database access.
- Use Hibernate as the ORM provider.
- Implement database operations through repository interfaces.
- Use @Transactional at the service layer to manage database transactions.
- Use Flyway for database schema migrations and version control.
- Apply database indexing, pagination, and query optimization where appropriate.
- Avoid unnecessary database queries and N+1 query problems.

## 4. REST API Development
- Follow RESTful API design principles.
- Use appropriate HTTP methods and status codes.
- Implement request validation using Jakarta Bean Validation.
- Use standardized API response structures where appropriate.
- Implement global exception handling using @RestControllerAdvice.
- Maintain consistent error response structures.
- Use OpenAPI for API documentation.
- Enable Swagger UI for interactive API exploration.
- Implement idempotent operations for critical endpoints to support safe retries.

## 5. Application Security
- Implement authentication and authorization using Spring Security.
- Use JWT-based authentication and authorization where appropriate.
- Validate JWT tokens and enforce role-based access control.
- Secure sensitive endpoints and application resources.
- Never expose credentials, tokens, or sensitive information in application logs.
- Store secrets securely using environment variables or a secrets management solution.

## 6. Microservices Architecture
- Design microservices with clear business responsibilities.
- Maintain loose coupling between services.
- Use REST APIs for synchronous request-response communication.
- Use Apache Kafka for asynchronous, event-driven communication.
- Implement an API Gateway for:
    - Request routing
    - Centralized security enforcement
    - Request logging
    - Rate limiting
- Use load balancing to distribute traffic across service instances.
- Use Spring Cloud Netflix Eureka for service discovery when required.
- Use Spring Cloud Config for centralized configuration management.

## 7. Distributed Transactions and Event Processing
- Use the Transactional Outbox Pattern to reliably publish events after database transactions.
- Implement the SAGA Pattern for long-running distributed transactions and workflows.
- Use Spring State Machine when complex state transitions require explicit management.
- Design Kafka consumers to handle duplicate events safely.
- Implement idempotent event processing where necessary.
- Maintain data consistency across microservices using appropriate distributed transaction patterns.

## 8. Resilience and Fault Tolerance
- Use Resilience4j for:
    - Retry
    - Circuit Breaker
    - Rate Limiter
    - Timeout handling
    - Bulkhead isolation
- Configure retries with appropriate limits and backoff strategies.
- Use Dead Letter Queues (DLQ) for messages that cannot be processed successfully.
- Implement fallback mechanisms where appropriate.
- Apply rate limiting and throttling to protect APIs from excessive requests.
- Avoid retrying non-transient failures unnecessarily.

## 9. Caching and Performance Optimization
- Use Spring Cache for application-level caching.
- Use Redis as the distributed caching provider.
- Cache frequently accessed data to reduce database load.
- Configure appropriate cache expiration policies.
- Implement cache eviction and invalidation strategies.
- Optimize database queries and API response times.
- Avoid caching sensitive or frequently changing data without appropriate controls.

## 10. Unit Testing and Code Quality
- Use JUnit 5 for unit testing.
- Use Mockito to mock external dependencies.
- Write focused tests that verify business behavior.
- Test service-layer business logic independently.
- Cover positive scenarios, negative scenarios, and edge cases.
- Use integration tests where interactions between components need verification.
- Maintain readable and maintainable test cases.
- Use SonarQube for static code analysis and code quality checks.

## 11. Logging, Monitoring, and Observability
- Implement centralized application logging.
- Use SLF4J with the Spring Boot logging framework.
- Include correlation IDs and trace IDs in logs where appropriate.
- Use Spring Boot Actuator for:
    - Application health checks
    - Application information
    - Metrics
- Use Micrometer Tracing with Zipkin for distributed tracing.
- Use Prometheus for metrics collection.
- Use Grafana for metrics visualization and monitoring.
- Avoid logging sensitive application or user information.

## 12. Environment Configuration
- Use Spring Profiles to manage:
    - DEV
    - QA
    - PROD
- Maintain separate environment-specific configuration files.
- Use Spring Cloud Config for centralized configuration where appropriate.
- Never hardcode database passwords, API keys, or secrets.
- Do not commit secrets or sensitive configuration files to Git.
- Include Spring Boot DevTools for local development only.

## 13. Docker and Containerization
- Containerize Spring Boot applications using Docker.
- Provide Dockerfiles for application services.
- Use Docker Compose to manage local multi-container environments.
- Include required infrastructure services such as databases, Redis, and Kafka.
- Maintain environment-specific Docker Compose configurations where necessary.
- Use environment variables for container configuration.
- Avoid embedding sensitive information in Docker images or configuration files.

## 14. CI/CD and Deployment
- Use GitHub Actions for CI/CD pipelines.
- Configure workflows to run on:
    - Pull requests
    - Merges to the main branch
- Automate:
    - Application builds
    - Unit testing
    - Integration testing
    - Code quality analysis
    - Docker image creation
    - Application deployment
- Ensure deployments occur only after required quality checks succeed.
- Keep deployment credentials securely managed.

## 15. General Development Guidelines
- Generate clean, readable, maintainable, and production-ready code.
- Follow existing project architecture and naming conventions.
- Prefer reusable components over duplicated logic.
- Avoid unnecessary complexity and overengineering.
- Apply appropriate exception handling and validation.
- Consider security, performance, scalability, and maintainability.
- Provide meaningful method names and concise documentation.
- Do not introduce additional frameworks or infrastructure unless required.
- When generating code, include the necessary imports and relevant tests.
- Prefer established project patterns over introducing new architectural approaches.


