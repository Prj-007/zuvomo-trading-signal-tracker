# Zuvomo Trading Signal Tracker

Spring Boot backend for creating and tracking trading signals against Binance public prices.

## Tech Stack

- Java 17+
- Spring Boot 3
- Spring MVC
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven Wrapper
- JUnit 5 / Mockito
- Swagger / OpenAPI via springdoc-openapi

## Features

- Create BUY and SELL trading signals.
- Validate direction-specific stop loss and target rules.
- Allow entry times up to 24 hours in the past.
- Persist signal state in PostgreSQL.
- Fetch live prices from Binance public API.
- Evaluate status transitions:
  - `OPEN`
  - `TARGET_HIT`
  - `STOPLOSS_HIT`
  - `EXPIRED`
- Keep final states final.
- Calculate realized ROI to two decimal places for target/stop outcomes.

## Architecture

The project uses a layered structure:

- `controller`: REST endpoints.
- `dto`: request and response payloads.
- `domain`: JPA entity and enums.
- `repository`: Spring Data JPA repositories.
- `service`: validation, status evaluation, ROI, and orchestration.
- `price`: Binance client abstraction and implementation.
- `exception`: global exception handling.

Business flow:

1. `POST /api/signals` validates the request.
2. A signal is saved as `OPEN`.
3. Reads through `GET /api/signals`, `GET /api/signals/{id}`, or `GET /api/signals/{id}/status` refresh open signals.
4. If a signal is expired, it becomes `EXPIRED` and never transitions again.
5. If not expired, the app fetches the current Binance price and checks target/stop loss rules.
6. `TARGET_HIT`, `STOPLOSS_HIT`, and `EXPIRED` are final states.

More detail is in [ARCHITECTURE.md](ARCHITECTURE.md).

## Local Setup

Prerequisites:

- Java 17 or newer.
- Docker Desktop if you want the included PostgreSQL setup.
- Internet access for Maven dependencies and Binance public prices.

Start PostgreSQL:

```bash
docker compose up -d postgres
```

Run the application:

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On Windows, run the same Docker command from PowerShell in the project folder before starting the app:

```powershell
docker compose up -d postgres
.\mvnw.cmd spring-boot:run
```

Build and run the packaged jar:

```bash
./mvnw package
java -jar target/trading-signal-tracker-0.0.1-SNAPSHOT.jar
```

Windows:

```powershell
.\mvnw.cmd package
java -jar target\trading-signal-tracker-0.0.1-SNAPSHOT.jar
```

The default database configuration is:

```text
jdbc:postgresql://localhost:5432/zuvomo_signals
username: postgres
password: postgres
```

Override with environment variables if needed:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/zuvomo_signals
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=postgres
```

## API Documentation

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

## API Examples

Use UTC timestamps. When copying these examples, set `entryTime` to the current time or a time within the last 24 hours, and set `expiryTime` after `entryTime`.

Create BUY signal:

```bash
curl -X POST http://localhost:8080/api/signals \
  -H 'Content-Type: application/json' \
  -d '{
    "symbol": "BTCUSDT",
    "direction": "BUY",
    "entryPrice": 60000,
    "stopLoss": 59000,
    "targetPrice": 62000,
    "entryTime": "2026-06-27T08:00:00Z",
    "expiryTime": "2026-06-28T08:00:00Z"
  }'
```

Create SELL signal:

```bash
curl -X POST http://localhost:8080/api/signals \
  -H 'Content-Type: application/json' \
  -d '{
    "symbol": "ETHUSDT",
    "direction": "SELL",
    "entryPrice": 3500,
    "stopLoss": 3600,
    "targetPrice": 3300,
    "entryTime": "2026-06-27T08:00:00Z",
    "expiryTime": "2026-06-28T08:00:00Z"
  }'
```

Get all signals:

```bash
curl http://localhost:8080/api/signals
```

Get signal by ID:

```bash
curl http://localhost:8080/api/signals/1
```

Get status:

```bash
curl http://localhost:8080/api/signals/1/status
```

Delete signal:

```bash
curl -X DELETE http://localhost:8080/api/signals/1
```

## Tests

Run:

```bash
./mvnw test
```

The tests cover:

- BUY validation.
- SELL validation.
- Time validation.
- TARGET_HIT transitions.
- STOPLOSS_HIT transitions.
- EXPIRED transitions.
- Final state immutability.
- BUY ROI.
- SELL ROI.

## Notes

- Binance endpoint used: `https://api.binance.com/api/v3/ticker/price?symbol=BTCUSDT`
- No Binance API key is required.
- The database schema is created by Hibernate for this assignment using `spring.jpa.hibernate.ddl-auto=update`.
- For production, Flyway migrations should replace automatic schema updates.
