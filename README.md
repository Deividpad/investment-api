# Investment API

Investment API is a Spring Boot service for managing clients, investment fund subscriptions, subscription cancellations, and transaction history.

The application uses MongoDB for persistence, Spring Validation for request validation, MapStruct for request/response mapping, and a centralized exception handler for consistent API errors.

## Architecture Overview

The project follows a layered architecture with clear separation between the web, application, domain, and persistence concerns.

```text
REST Clients
    |
    v
Controllers
    |
    v
Application Services
    |
    +--> Domain Models and Rules
    |
    +--> Ports
           |
           v
     Persistence Adapters
           |
           v
         MongoDB
```

### Main Layers

- `adapters/web`: REST controllers, request/response DTOs, and web exception handling
- `application/service`: use case orchestration and business flow coordination
- `application/ports/in`: input contracts used by controllers
- `application/ports/out`: persistence and external system abstractions
- `application/result`: immutable response objects returned by services
- `application/command`: immutable input objects passed into services
- `domain/model`: core business entities and rules
- `domain/enums`: business codes, statuses, and categories
- `adapters/persistence`: MongoDB documents, repositories, and mappers
- `adapters/notification`: notification publishing adapter

## Technology Stack

- Java 21
- Spring Boot 4.1.x
- Spring Web
- Spring Data MongoDB
- Spring Validation
- MapStruct
- Lombok
- Springdoc OpenAPI
- JUnit 5
- Mockito
- Spring Boot Test

## Domain Capabilities

The service currently supports these business flows:

- Create a client
- Subscribe a client to an investment fund
- Unsubscribe a client from an investment fund
- Retrieve a client transaction history

## Business Rules

### Client

- Email must be unique.
- Initial balance is stored on the client record.
- Debit operations fail when the balance is null or lower than the requested amount.
- Credit operations initialize a null balance to zero before adding the amount.

### Subscription

- A client must exist before subscribing or unsubscribing.
- The fund must exist before subscribing or unsubscribing.
- A client cannot subscribe to the same fund twice while an active subscription exists.
- Subscription requires sufficient funds for the fund minimum amount.
- Successful subscribe and unsubscribe operations create a transaction record.
- Subscription state is tracked with `ACTIVE` and `CANCELLED`.

### Transactions

- Opening transactions are created when a subscription is created.
- Cancellation transactions are created when a subscription is cancelled.
- Transaction history is returned in descending order by creation time.

## REST API

The application runs with this context path:

`/investment/api/v1`

Base server port:

`8080`

### Client

- `POST /client`

Creates a new client.

### Fund Subscription

- `POST /fund/subscription/subscribe`
- `POST /fund/subscription/unsubscribe`

Creates or cancels a fund subscription.

### Transaction History

- `GET /transaction/{clientId}/transactions`

Returns the transaction history for a client.

## Request Validation

Request payloads are validated at the controller boundary.

The API returns `400 Bad Request` for invalid payloads such as:

- blank required fields
- invalid email format
- null required enum values
- malformed JSON values

## Error Response

All handled errors are translated by `GlobalExceptionHandler` into a consistent response body:

```json
{
  "timestamp": "2026-08-17T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "Email already exists",
  "path": "/investment/api/v1/client"
}
```

## Project Structure

```text
src/main/java/com/investment/api
├── adapters
│   ├── notification
│   ├── persistence
│   └── web
├── application
│   ├── command
│   ├── exceptions
│   ├── ports
│   ├── result
│   └── service
└── domain
    ├── enums
    ├── exception
    └── model
```

## Configuration

The application expects a MongoDB connection string in the `MONGO_URI` environment variable.

Example:

```bash
export MONGO_URI='mongodb://localhost:27017/investment'
```

The runtime configuration is defined in `src/main/resources/application.yaml`.

## Run Locally

### 1. Start MongoDB

Make sure MongoDB is available locally or in your target environment.

### 2. Set the connection string

```bash
export MONGO_URI='mongodb://localhost:27017/investment'
```

### 3. Start the application

```bash
./mvnw spring-boot:run
```

The API will be available at:

`http://localhost:8080/investment/api/v1`

## Build and Test

Run the full test suite:

```bash
./mvnw test
```

Compile without running tests:

```bash
./mvnw -DskipTests compile
```

## Seed Data

The repository includes a fund catalog file at:

`src/main/resources/data/investment-funds.json`

This file defines the available funds, their minimum amounts, and their categories.

## Tests

The test suite includes coverage for:

- client domain rules
- fund subscription domain rules
- transaction domain factories
- client service behavior
- subscription service behavior
- client controller request handling and validation

## Notes on Design

This service is intentionally small and explicit:

- controllers do request/response mapping only
- services own orchestration and business rules
- domain models enforce local invariants
- persistence adapters isolate MongoDB details
- exceptions are normalized in one place

That keeps the application easy to extend without collapsing business logic into the web layer or leaking persistence details into the domain.
