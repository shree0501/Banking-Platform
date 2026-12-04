# 🏦 Java Full Stack Financial Services Platform (Banking)

A microservices-based banking application showing REST APIs, layered architecture, JPA/Hibernate data access, PostgreSQL optimization, and Kafka event-driven communication, with an Angular UI.

## Architecture

```
Angular UI ──► transaction-service (8082) ──► Kafka topic "transactions" ──► account-service (8081)
     │                  │                                                         │
     └──────────────────┴──────────────► PostgreSQL (transactions_db / accounts_db)
```

- **account-service**: creates accounts, searches them, and consumes transfer events to update balances.
- **transaction-service**: validates transfer requests, saves them, and publishes events to Kafka.
- **frontend**: Angular 17 (standalone components) that calls both REST APIs.

## Tech stack
Java 17, Spring Boot 3, Spring Data JPA, Hibernate, PostgreSQL, Apache Kafka, Angular 17, TypeScript, Docker, Jenkins.

## Highlights
- **Layered architecture:** controller → service → repository → entity, with DTO records and validation.
- **Java Streams and lambdas:** see `AccountService.totalsByType()`.
- **Query optimization:** indexes on `accountNumber`, `holderName`, and transaction accounts; JPQL queries; a PostgreSQL stored function (`account_summary()`) called from the repository.
- **Event-driven design:** transfers are accepted with `202 Accepted`, published to Kafka, and applied asynchronously.
- **Testing:** JUnit 5 and Mockito unit tests (`mvn test`).
- **CI/CD:** `Jenkinsfile` runs tests, builds the frontend, and builds Docker images.

## Run with Docker
```bash
docker compose up --build
```
Then start the UI:
```bash
cd frontend && npm install && npm start    # http://localhost:4200
```

## API examples
```bash
# Create accounts
curl -X POST localhost:8081/api/accounts -H "Content-Type: application/json" \
  -d '{"holderName":"Asha","type":"SAVINGS","initialDeposit":5000}'

# Transfer (use real account numbers from the response above)
curl -X POST localhost:8082/api/transactions -H "Content-Type: application/json" \
  -d '{"fromAccount":"AC...","toAccount":"AC...","amount":250}'

# Other endpoints
GET  localhost:8081/api/accounts?name=As
GET  localhost:8081/api/accounts/summary      # stored function
GET  localhost:8081/api/accounts/totals       # Java Streams
GET  localhost:8082/api/transactions/account/{accountNumber}
```

## Possible improvements
Spring Security with JWT, an API gateway, a Kafka dead-letter topic, the outbox pattern, and integration tests with Testcontainers.
