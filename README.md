# Rate Limiter Service

A Spring Boot service that applies request rate limiting with Redis-backed algorithms and rule management APIs.

## What it does

- Supports two algorithms: `SLIDING_WINDOW` and `TOKEN_BUCKET`
- Applies rules by priority for each request path:
  - `USER` (from `X-USER-ID` header)
  - `IP` (from client IP)
  - `GLOBAL` (path-level)
- Exposes response headers:
  - `X-RateLimit-Limit`
  - `X-RateLimit-Remaining`
  - `X-RateLimit-Reset`
- Returns HTTP `429` when a request exceeds limits

## Tech stack

- Java 21, Spring Boot 3
- Spring Web + Spring Data JPA + Validation
- MySQL (rules persistence)
- Redis (runtime counters/state)

## Quick start

1. Create/update local `.env` :

```env
SERVER_PORT=
DB_URL=
DB_USERNAME=
DB_PASSWORD=
```

2. Ensure MySQL and Redis are running locally.
3. Run the app:

```bash
./mvnw spring-boot:run
```

On Windows:

```bat
mvnw.cmd spring-boot:run
```

Note: `application.properties` reads values from environment variables. If your runner does not auto-load `.env`, set environment variables in your terminal or IDE run configuration.

## Main APIs

- Rule management: `GET/POST/PUT/DELETE /admin/rules`
- Sample protected endpoints:
  - `GET /api/demo`
  - `GET /api/login`
  - `GET /api/payment`
