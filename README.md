# TPV Backend

REST API backend for a **POS (Point of Sale) payment gateway platform**, built with Java 21 and Spring Boot 4. Designed to handle the full lifecycle of payment processing, merchant management, technician support, and ticketing — with a focus on security, scalability, and clean architecture.

> Companion frontend: [tpv-frontend](https://github.com/fgs36-ua/tpv-frontend)

---

## Features

- **Authentication & Authorization** — JWT-based stateless auth with BCrypt password hashing and role-based access control (`ADMIN`, `SUPPORT`, `MERCHANT`)
- **Payment Processing** — Payment initialization, status tracking, and external checkout flow
- **Refund Management** — Internal and external refund requests with full audit trail
- **Merchant Management** — Merchant onboarding, API key generation, plan subscriptions, and profile updates
- **Subscription Plans** — Configurable plans with public listing
- **Technician System** — Technician assignment, ratings, and performance tracking
- **Support Ticketing** — Ticket creation with real-time chat messaging per ticket
- **Transaction Statistics** — Chart data and aggregated stats for admin dashboards
- **Email Notifications** — Transactional emails via SendGrid (password reset, alerts)
- **Rate Limiting** — Redis-backed request throttling per client
- **API Documentation** — Auto-generated Swagger UI via SpringDoc OpenAPI

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4 |
| Security | Spring Security + JWT |
| Persistence | Spring Data JPA + Hibernate |
| Database | MySQL |
| Cache / Rate limiting | Redis |
| Email | SendGrid |
| Documentation | SpringDoc OpenAPI (Swagger UI) |
| Build | Maven |
| Containerization | Docker (multi-stage build) |

---

## Project Structure

```
src/main/java/com/tpv/backend/
├── config/         # Security, JWT, OpenAPI, Redis, SendGrid config
├── controller/     # REST controllers (Auth, Payment, Merchant, Admin, ...)
├── dto/            # Request/Response DTOs
├── entity/         # JPA entities (Merchant, Transaction, Ticket, ...)
├── exception/      # Custom exceptions & global error handling
├── repository/     # Spring Data JPA repositories
├── security/       # JWT filter & token utilities
├── service/        # Business logic layer
└── utils/          # Constants and shared helpers
```

---

## Getting Started

### Prerequisites

- Java 21
- Maven 3.9+
- MySQL database
- Redis instance
- SendGrid API key

### Configuration

Copy the example properties file and fill in your values:

```bash
cp local.properties.example local.properties
```

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tpvv
spring.datasource.username=your_user
spring.datasource.password=your_password

spring.sendgrid.api-key=SG.your_api_key
spring.mail.username=your_email@example.com

spring.data.redis.host=your_redis_host
spring.data.redis.port=6379
spring.data.redis.password=your_redis_password

jwt.secret=your_base64_secret
```

### Run locally

```bash
./mvnw spring-boot:run
```

### Run with Docker

```bash
docker build -t tpv-backend .
docker run -p 8080:8080 --env-file local.properties tpv-backend
```

---

## API Documentation

Once running, the Swagger UI is available at:

```
http://localhost:8080/swagger-ui.html
```

---

## License

This project was developed as part of a university software engineering course at the [University of Alicante](https://www.ua.es).
