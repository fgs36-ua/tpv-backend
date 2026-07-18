# TPV Virtual API

REST API for a virtual point-of-sale payment gateway. It provides a complete educational payment flow for external stores, merchant and transaction management, partial or full refunds, role-based administration, and a support ticket system.

[Live application](https://tpv-frontend.vercel.app/) | [Production Swagger UI](https://tpv-backend-cbbg.onrender.com/swagger-ui.html) | [Frontend repository](https://github.com/fgs36-ua/tpv-frontend)

> This is an academic payment simulator. It does not connect to a real card network or process real funds, and it must not be used with real payment card data.

## What It Does

- Exposes a server-to-server API that lets an external store initialize and verify payments using an `X-API-KEY` header.
- Creates a hosted checkout session and returns the customer to the merchant callback URL when the simulated payment finishes.
- Tracks transactions through `PENDING`, `COMPLETED`, `FAILED`, `PARTIALLY_REFUNDED`, and `REFUNDED` states.
- Supports partial and full refunds with a persistent refund history.
- Isolates each merchant's transactions, credentials, profile, plan, and support tickets.
- Provides separate capabilities for merchants, support technicians, and administrators.
- Assigns support tickets to available technicians and supports delegation, status changes, conversation history, and technician ratings.
- Produces aggregate transaction, merchant, ticket, and technician metrics for the administration dashboard.
- Documents the API with SpringDoc OpenAPI and Swagger UI.

## Payment Flow

The external store communicates with the TPV from its backend. The browser only handles the hosted checkout and the redirect back to the store.

```mermaid
sequenceDiagram
	actor Customer
	participant Store as External store
	participant Checkout as TPV frontend
	participant API as TPV API

	Customer->>Store: Confirms the order
	Store->>API: POST /api/v1/payments/init (X-API-KEY)
	API-->>Store: token + paymentUrl
	Store-->>Customer: Redirect to paymentUrl
	Customer->>Checkout: Enters test card details
	Checkout->>API: POST /api/v1/payments/pay
	API-->>Checkout: COMPLETED or FAILED
	Checkout-->>Customer: Redirect to callbackUrl
	Customer->>Store: token + status
	Store->>API: GET /api/v1/payments/verify/{token} (X-API-KEY)
	API-->>Store: Authoritative transaction status
```

The merchant backend must always verify the returned token with the API before treating an order as paid. The callback query parameters are not, by themselves, proof of payment.

## Architecture

The project follows a layered Spring architecture: controllers define the HTTP boundary, services contain business rules, repositories isolate persistence, and DTOs limit the data exposed by the API.

```mermaid
flowchart TB
	Browser[Customer or platform user] -->|HTTPS| Frontend[Vue 3 SPA<br/>Vercel]
	Store[External store backend] -->|REST + X-API-KEY| Security
	Frontend -->|REST + JWT| Security

	subgraph Render[Spring Boot API on Render]
		Security[Security filter chain<br/>CORS, rate limit, JWT, RBAC]
		Controllers[REST controllers]
		Services[Business services]
		Repositories[Spring Data JPA repositories]
		Security --> Controllers --> Services --> Repositories
	end

	Repositories --> MySQL[(MySQL<br/>Aiven)]
	Security --> Redis[(Redis<br/>Upstash)]
	Services -. email notifications .-> SendGrid[SendGrid]
	UptimeRobot[UptimeRobot] -. health check every 5 min .-> Render
```

### Hosted Environment

| Component | Service | Purpose |
| --- | --- | --- |
| SPA | Vercel | Hosts the Vue frontend |
| REST API | Render | Runs the containerized Spring Boot service |
| Relational database | Aiven for MySQL | Stores platform and payment simulation data |
| Distributed cache | Upstash Redis | Shares Bucket4j rate-limit state |
| Transactional email | SendGrid | Implements account and password-reset notifications |
| Availability monitor | UptimeRobot | Calls the Render service every 5 minutes to avoid the free instance sleeping after 15 minutes |

The public demo uses free or time-limited infrastructure. Email-dependent features are currently unavailable because the SendGrid free allowance expired. SendGrid was selected because Render blocks outbound SMTP ports `25`, `465`, and `587` on this deployment tier.

## Data Model

```mermaid
erDiagram
	SUBSCRIPTION_PLANS ||--o{ MERCHANTS : assigned_to
	MERCHANTS ||--o{ TRANSACTIONS : owns
	TRANSACTIONS ||--o{ REFUNDS : receives
	MERCHANTS ||--o{ TICKETS : opens
	TECHNICIANS o|--o{ TICKETS : handles
	TICKETS ||--o{ TICKET_MESSAGES : contains
	TECHNICIANS o|--o{ TICKET_MESSAGES : authors
	TICKETS ||--o| TECHNICIAN_RATINGS : receives
	TECHNICIANS ||--o{ TECHNICIAN_RATINGS : receives
	MERCHANTS ||--o{ TECHNICIAN_RATINGS : submits

	SUBSCRIPTION_PLANS {
		int id PK
		enum name
		decimal price
		text description
	}
	MERCHANTS {
		int id PK
		string fiscal_name
		string contact_email UK
		string password_hash
		string api_key_secret UK
		enum status
		int plan_id FK
	}
	TRANSACTIONS {
		bigint id PK
		int merchant_id FK
		decimal amount
		string currency
		string card_number
		enum status
		string token UK
		string callback_url
		string external_reference
	}
	REFUNDS {
		bigint id PK
		bigint transaction_id FK
		decimal amount
		string reason
	}
	TECHNICIANS {
		int id PK
		string full_name
		string email UK
		string password_hash
		enum role
		boolean is_available
		boolean active
	}
	TICKETS {
		bigint id PK
		int merchant_id FK
		int technician_id FK
		string subject
		enum status
	}
	TICKET_MESSAGES {
		bigint id PK
		bigint ticket_id FK
		int author_technician_id FK
		enum sender_type
		text message_body
	}
	TECHNICIAN_RATINGS {
		bigint id PK
		bigint ticket_id FK,UK
		int technician_id FK
		int merchant_id FK
		tinyint rating
		text comment
	}
	PASSWORD_RESET_TOKENS {
		bigint id PK
		string token UK
		string email
		enum user_type
		timestamp expiry_date
	}
```

`PASSWORD_RESET_TOKENS` is intentionally independent because a reset request may belong to either a merchant or a technician.

## Security

### Implemented

- Stateless authentication with signed JWTs and role-based authorization for `MERCHANT`, `SUPPORT`, and `ADMIN`.
- BCrypt password hashing through Spring Security.
- Merchant API keys for server-to-server payment and refund operations.
- Redis-backed Bucket4j rate limiting by merchant key or client IP.
- CORS restrictions for the deployed frontend and local development origin.
- DTO-based responses and merchant-scoped queries to reduce accidental data exposure.
- Schema validation at startup with `spring.jpa.hibernate.ddl-auto=validate`.

### Production Hardening Roadmap

The current card and API-key storage is suitable only for an academic simulator. A production-oriented evolution would prioritize:

1. **Eliminate stored card numbers.** Delegate card collection to a PCI DSS-compliant payment service provider and store only its payment token, card brand, and last four digits.
2. **Protect API keys at rest.** Display a key only once, keep a short public key identifier for lookup, and store a keyed hash such as HMAC-SHA-256 for constant-time verification. API keys do not need reversible encryption.
3. **Encrypt only data that must be recovered.** If a constrained exercise requires reversible sensitive fields, use authenticated envelope encryption such as AES-256-GCM with keys held outside the database in a KMS, plus rotation and access auditing.
4. **Harden browser sessions.** Move user sessions from browser storage to short-lived access tokens with rotating refresh tokens in `HttpOnly`, `Secure`, `SameSite` cookies.
5. **Add fraud controls and observability.** Introduce idempotency keys, audit events, anomaly detection, secret rotation, centralized logs, and alerts without logging credentials or payment data.

## Technology Stack

| Area | Technology |
| --- | --- |
| Language and runtime | Java 21 |
| Framework | Spring Boot 4.0 |
| HTTP and validation | Spring Web MVC, Jakarta Validation |
| Security | Spring Security, JWT, BCrypt |
| Persistence | Spring Data JPA, Hibernate, MySQL |
| Rate limiting | Bucket4j, Redis, Lettuce |
| Email | SendGrid Java API |
| API documentation | SpringDoc OpenAPI, Swagger UI |
| Build and packaging | Maven Wrapper, Docker multi-stage build |

## Project Structure

```text
src/main/java/com/tpv/backend/
|-- config/         # Security, JWT, OpenAPI, Redis, CORS and email configuration
|-- controller/     # REST endpoints
|-- dto/            # Validated request and response contracts
|-- entity/         # JPA entities and state enums
|-- exception/      # Domain exceptions and global HTTP error handling
|-- repository/     # Spring Data repositories and scoped queries
|-- security/       # JWT and rate-limit filters
|-- service/        # Payment, refund, support and administration rules
`-- utils/          # Shared constants and email composition helpers
```

## Run Locally

### Requirements

- Java 21. Maven is not required globally because the repository includes Maven Wrapper.
- MySQL 8-compatible database.
- Redis instance with TLS support when using the default configuration.
- SendGrid credentials only if email flows need to be tested.

Copy the local configuration template:

```bash
cp local.properties.example local.properties
```

Then set the database, Redis, JWT, and optional SendGrid values in `local.properties`. This file is ignored by Git and must never be committed.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tpvv?ssl-mode=REQUIRED
spring.datasource.username=your_user
spring.datasource.password=your_password

spring.data.redis.host=your_redis_host
spring.data.redis.port=6379
spring.data.redis.password=your_redis_password
spring.data.redis.ssl.enabled=true

jwt.secret=your_base64_secret

spring.sendgrid.api-key=SG.your_api_key
spring.mail.username=verified_sender@example.com
```

Start the API on `http://localhost:8080`:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Swagger UI is available at [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html), and the OpenAPI document at [http://localhost:8080/api-docs](http://localhost:8080/api-docs).

### Docker

```bash
docker build -t tpv-backend .
docker run --rm -p 8080:8080 --env-file .env tpv-backend
```

The `.env` file used by Docker should define the uppercase environment variables documented in `src/main/resources/application.properties`, including `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `SPRING_DATA_REDIS_HOST`, `SPRING_DATA_REDIS_PASSWORD`, `JWT_SECRET`, and `FRONTEND_URL`.

## Academic Context

Developed by Fabián Godoy Silvestre, Saúl Conejo Mínguez, Javier Sánchez Villaescusa, and Wesley Fabián Murillo Castro as a team project for the [**Ingeniería Web** course (code 34043, 2025-26)](https://cvnet.cpd.ua.es/Guia-Docente/GuiaDocente/Index?wlengua=es&wcodasi=34043&scaca=2025-26) at the [University of Alicante](https://www.ua.es/).

The platform is a learning project intended to demonstrate API design, layered architecture, authentication and authorization, persistence, third-party integrations, interoperability between teams, and cloud deployment. It is not a certified payment processor.
