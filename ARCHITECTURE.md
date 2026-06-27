# Architecture Overview

This backend is a small layered Spring Boot application for storing trading signals and checking their latest status against Binance public prices.

## Main Flow

The API starts in `SignalController`, which exposes the `/api/signals` endpoints. Requests are mapped into DTO records so the controller stays thin and the validation rules are easy to see. `TradingSignalService` owns the use cases: create a signal, list signals, fetch one signal, fetch only the status, and delete a signal.

When a signal is created, `SignalValidationService` checks the business rules before anything is saved. BUY signals must have a stop loss below the entry price and a target above it. SELL signals use the opposite rule. Expiry must be after entry time, and entry time can be at most 24 hours in the past.

Reads refresh signal state before returning it. If a signal is already final, it is returned unchanged. If it has passed expiry, it becomes `EXPIRED`. Otherwise `SignalStatusService` asks the `PriceClient` for the live Binance price and evaluates target or stop-loss rules. This keeps the status logic in one place instead of spreading it through controllers.

## Package Structure

- `controller`: REST endpoints and HTTP status mapping.
- `dto`: request and response payloads.
- `domain`: JPA entity and enums.
- `repository`: database access through Spring Data JPA.
- `service`: business validation, status evaluation, ROI calculation, and use-case orchestration.
- `price`: price-client abstraction and Binance implementation.
- `exception`: centralized error responses.
- `config`: shared Spring beans such as `Clock` and `RestClient.Builder`.

## Status Rules

Signals start as `OPEN`. The final statuses are `TARGET_HIT`, `STOPLOSS_HIT`, and `EXPIRED`; once a signal reaches one of these states, later API calls will not change it.

For BUY signals, the target is hit when the live price is greater than or equal to `targetPrice`, and stop loss is hit when the live price is less than or equal to `stopLoss`.

For SELL signals, the target is hit when the live price is less than or equal to `targetPrice`, and stop loss is hit when the live price is greater than or equal to `stopLoss`.

Realized ROI is calculated only for target or stop-loss outcomes and rounded to two decimals. Expired signals keep ROI as `null`.

## Data and Testing

PostgreSQL is the runtime database. The included Docker Compose file starts a local PostgreSQL container with the same default credentials used by `application.properties`.

Tests use an in-memory H2 database and a mocked/fixed price client where needed. This allows validation, status transitions, ROI, controller behavior, and error handling to be checked without depending on the live Binance service.
