# Bank System

This repository contains a small banking system built as two Spring Boot microservices:

- `ms-client` manages customers.
- `ms-account` manages customer references, accounts, and transactions.

The services are split by business domain and communicate through Kafka events.

## What Is This Project?

The system models a basic banking flow:

1. A customer is created in `ms-client`.
2. `ms-client` publishes a customer reference event to Kafka.
3. `ms-account` consumes that event and stores a local customer reference record.
4. Once the customer exists and is active, `ms-account` can create an account.
5. The account can then receive deposits and withdrawals.

Each service owns its own persistence model and exposes its own REST API.

## Architecture

The repository is a Maven multi-module project:

- Root: aggregator POM
- `ms-client`: customer service
- `ms-account`: account and transaction service

The diagram below shows the runtime split and the main data flow:

![Bank system architecture](docs/architecture.svg)

High-level flow:

```text
Client API  ->  Kafka topic: customer-events  ->  Account API / local customer reference
```

Runtime responsibilities:

- `ms-client`
  - customer CRUD
  - password updates
  - customer status updates
  - publishes `CustomerReferenceEventDTO` messages

- `ms-account`
  - consumes customer reference events
  - creates and updates accounts
  - processes deposits and withdrawals
  - exposes account statement queries
  - sends failed customer events to a dead-letter topic

The Docker compose setup also provides:

- PostgreSQL
- Kafka
- Kafka UI

## Technologies

- Java 21
- Spring Boot 3.5.x
- Spring Web
- Spring Data JPA
- Spring Validation
- Spring Kafka
- Liquibase
- PostgreSQL
- PostgreSQL Testcontainers for `ms-account` integration tests
- MapStruct
- Lombok
- JUnit 5
- Mockito
- MockMvc

## How The Microservices Communicate

Communication is asynchronous and event-driven.

- `ms-client` publishes customer lifecycle events to `customer-events`.
- `ms-account` consumes those events and stores a local `customer_reference` row.
- If message consumption fails repeatedly, the account service routes the event to `customer-events.DLT`.

This keeps the account service decoupled from direct synchronous calls into the customer service.

## How To Run Everything

The easiest way is with Docker Compose from the repository root:

```bash
docker compose up -d --build
```

Before running it, make sure `DB_USERNAME` and `DB_PASSWORD` are set in your shell or `.env` file, because the compose stack uses them for PostgreSQL and both services.

This starts:

- PostgreSQL on `5432`
- Kafka on `29092`
- Kafka UI on `8090`
- `ms-client` on `8085`
- `ms-account` on `8095`

The PostgreSQL container initializes two databases:

- `client_db`
- `account_db`

Service base URLs:

- `ms-client`: `http://localhost:8085/bank/client/api/v1`
- `ms-account`: `http://localhost:8095/bank/account/api/v1`

API documentation:

- `ms-client` Swagger UI: `http://localhost:8085/bank/client/api/v1/swagger-ui/index.html`
- `ms-account` Swagger UI: `http://localhost:8095/bank/account/api/v1/swagger-ui/index.html`

Postman collection:

- `docs/bank_app.postman_collection.json`
- It includes the main requests needed to exercise both services end to end.

If you run the services outside Docker, both modules expect PostgreSQL and Kafka to be available and the usual environment variables to be set:

- `DB_USERNAME`
- `DB_PASSWORD`

Then start each module with its local profile:

```bash
./mvnw -pl ms-client spring-boot:run -Dspring-boot.run.profiles=local
./mvnw -pl ms-account spring-boot:run -Dspring-boot.run.profiles=local
```

## How To Run Tests

Run the full test suite from the root:

```bash
./mvnw test
```

Or run a single module:

```bash
./mvnw -pl ms-client test
./mvnw -pl ms-account test
```

`ms-client` unit tests are pure JVM tests.

`ms-account` integration tests use PostgreSQL Testcontainers and require a working Docker Desktop or Docker-compatible daemon. Kafka listeners are disabled in the `test` profile, but the integration context still needs Docker because of the PostgreSQL container.

## Assumptions Made

- Each microservice owns its own database.
- Customer records are propagated from `ms-client` to `ms-account` through Kafka.
- An account can only be created for a customer that already exists in the account service reference table.
- The account service expects an active customer before account creation.
- Liquibase is the source of truth for schema creation.
- The integration test for `ms-account` exercises the real HTTP layer plus persistence, and uses PostgreSQL Testcontainers instead of a local database.
- Kafka is disabled only in the `test` profile for `ms-account`; production and local profiles still use Kafka.

## Future Improvements

- Add consumer contract tests for the Kafka event payloads.
- Add health checks and readiness endpoints to both services.
- Tighten validation around event schema compatibility.
- Standardize DTO naming across services where the same concept is represented differently.
- Expand integration coverage for error paths and edge cases.
- Add OpenAPI examples for the main flows.
- Remove any remaining test-only bootstrap duplication between modules.
