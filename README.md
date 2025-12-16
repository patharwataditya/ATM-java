# ATM System (JavaFX client + Spring Boot backend + PostgreSQL)

## Prerequisites
- JDK 17+
- Maven 3.8+
- Docker + Docker Compose

## Quick start (Linux/macOS/Windows)
1. **Start Postgres**
   ```bash
   docker-compose up -d
   ```
2. **Run backend**
   ```bash
   cd atm-backend
   mvn spring-boot:run
   ```
   The API listens on `http://localhost:8080` and expects PostgreSQL on `localhost:5433`.
3. **Run desktop client**
   ```bash
   cd atm-client
   mvn javafx:run
   ```
   The client reads the backend base URL from `src/main/resources/config.properties`.

## Test credentials (seeded via Flyway)
- Card `4111111111111111` PIN `1234` (Amit Kumar)
- Card `4222222222222222` PIN `4321` (Priya Sharma)

## API examples
```bash
# login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"cardNumber":"4111111111111111","pin":"1234"}'

# withdraw (replace TOKEN with accessToken from login)
curl -X POST http://localhost:8080/atm/withdraw \
  -H "Authorization: Bearer TOKEN" -H "Content-Type: application/json" \
  -d '{"accountId":1,"amount":50.00}'

# transfer
curl -X POST http://localhost:8080/atm/transfer \
  -H "Authorization: Bearer TOKEN" -H "Content-Type: application/json" \
  -d '{"fromAccountId":1,"toAccountId":2,"amount":25.00}'

# transactions
curl -X GET "http://localhost:8080/transactions?accountId=1&limit=20" \
  -H "Authorization: Bearer TOKEN"
```

## Project layout
- `atm-backend`: Spring Boot REST API, Flyway migrations, JPA with optimistic/pessimistic locking, JWT auth. Currency default is INR; accounts are Current/Savings.
- `atm-client`: JavaFX desktop UI using `java.net.http.HttpClient` and in-memory JWT.
- `docker-compose.yml`: local PostgreSQL for dev.

## Security & concurrency notes
- PINs are stored hashed with BCrypt; card locks after 5 failed attempts for 15 minutes.
- JWT access tokens expire after 2 minutes to enforce inactivity timeout (client also logs out after 2 minutes idle).
- ATM operations run inside database transactions with `SELECT ... FOR UPDATE` on accounts plus optimistic versioning.
- Withdraw/transfer enforce non-negative balances; every money action writes a transaction record with status and timestamps.

## Tests
```bash
cd atm-backend
mvn test
```
Unit tests cover withdraw/transfer logic using the seeded in-memory database.

## Resetting the local database (after schema changes)
If Flyway reports a checksum mismatch (because the seed migration changed), reset dev data:
- If using Docker: `docker-compose down -v` then `docker-compose up -d` to recreate Postgres.
- Or run `psql -h localhost -p 5433 -U atm -c "DROP DATABASE atmdb; CREATE DATABASE atmdb;"` then start the backend again.
