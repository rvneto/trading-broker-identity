# Broker Identity API

Microservice responsible for authentication, JWT issuance, and user management in the **My Broker B3** ecosystem. It is the trust anchor of the platform — every other service relies on the tokens issued here.

> This service is part of a series of articles documenting the **My Broker B3** ecosystem.
> Follow the full series on [dev.to/rvneto](https://dev.to/rvneto).

---

## Architecture & Flow

```
[Client]
│
│  POST /api/v1/auth/register
│  POST /api/v1/auth/login
▼
[broker-identity-api]
│
├─ 1. Validate credentials → MySQL (users table)
├─ 2. Generate JWT         → { sub, userId, role, exp }
├─ 3. Create Wallet        → broker-wallet-api (Feign, non-blocking)
└─ 4. Return JWT           → Client

[broker-gateway-api] validates every downstream request using the same JWT secret
```

---

## Tech Stack

| Technology | Usage |
| :--- | :--- |
| **Java 21** + **Spring Boot 3.5.0** | Service core |
| **Spring Security** + **JJWT 0.12.6** | Authentication and JWT issuance |
| **Spring Cloud OpenFeign** | Wallet account creation on registration |
| **MySQL 8.0** + **Flyway** | User persistence and schema versioning |
| **SpringDoc OpenAPI** | Swagger UI documentation |

---

## REST API Endpoints

Base URL: `http://localhost:8089/api/v1`

| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| POST | `/auth/register` | Public | Create user + open Wallet account + return JWT |
| POST | `/auth/login` | Public | Authenticate + return JWT |
| GET | `/auth/me` | JWT | Return authenticated user profile |
| GET | `/users/{id}` | JWT (ADMIN) | Get user by ID |
| PATCH | `/users/{id}/status` | JWT (ADMIN) | Activate, deactivate or suspend user |

**Swagger UI**: [http://localhost:8089/swagger-ui.html](http://localhost:8089/swagger-ui.html)

### JWT Token Structure

```json
{
  "sub": "user@email.com",
  "userId": "e82b8e13-1df9-41ba-a961-a28a4fe4e38b",
  "role": "ROLE_CLIENT",
  "iat": 1714234567,
  "exp": 1714320967
}
```

### Register Payload Example

```json
{
  "name": "John Doe",
  "email": "john@broker.com",
  "password": "Secret@123"
}
```

---

## Environment Variables

| Variable | Description | Default |
| :--- | :--- | :--- |
| `DB_HOST` | MySQL host | `localhost` |
| `DB_PORT` | MySQL port | `3306` |
| `DB_USER` | MySQL username | `broker_user` |
| `DB_PASSWORD` | MySQL password | `broker_pass` |
| `JWT_SECRET` | JWT signing secret (must match gateway) | `my-super-secret-key-for-broker-b3-that-is-long-enough` |
| `WALLET_SERVICE_URL` | Wallet API base URL | `http://localhost:8085` |

---

## Prerequisites

Make sure the following services are running:

- MySQL on port `3306`
- `broker-wallet-api` on port `8085` (optional — registration succeeds even if wallet is unavailable)

---

## Running with Docker

```bash
docker build -t broker-identity-api .
```

```bash
docker run --network finance-network \
  -e DB_HOST=broker-identity-db \
  -e JWT_SECRET=your-secret \
  -e WALLET_SERVICE_URL=http://broker-wallet-api:8085 \
  broker-identity-api
```

---

## Health Check

- Endpoint: `GET /actuator/health`
- Port: `8089`