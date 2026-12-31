# LabCare — Laboratory Information Management System (LIMS)

A RESTful Laboratory Information Management System built with **Java 21**, **Spring Boot**, **Spring Security (JWT + RBAC)**, **PostgreSQL**, and **Docker**.

## Problem Statement

Diagnostic laboratories often rely on disconnected spreadsheets or paper registers to track patient registrations, test orders, technician results, doctor approvals, billing, and PDF reports—leading to billing errors, lost records, and slow turnaround times.

## Proposed Solution

LabCare centralizes the end-to-end laboratory workflow into a role-based REST API with automated invoice generation, strict state transitions for test verification, and secure report document storage.

## Features

- **JWT Authentication & RBAC**: Supports `ADMIN`, `DOCTOR`, `TECHNICIAN`, `RECEPTIONIST`, and `PATIENT` roles.
- **Patient Registry**: Create, update, and search patients by name or phone number.
- **Lab Test Catalog**: Manage test codes, categories, pricing, reference ranges, and turnaround times.
- **Test Order Lifecycle**: Tracks `ORDERED` → `SAMPLE_COLLECTED` → `IN_PROGRESS` → `COMPLETED` → `VERIFIED` (doctor/admin verification enforced).
- **Automated Billing**: Automatically generates a `PENDING` invoice when a test order is created and supports payment recording.
- **Report Storage**: Upload and download lab report documents per order with path-traversal protection.

## Technology Stack

- **Backend**: Java 21, Spring Boot 4.2.1, Spring Web, Spring Data JPA, Spring Security, Bean Validation
- **Database**: PostgreSQL 16 (production), H2 in-memory (test profile)
- **Infrastructure**: Docker, Docker Compose, GitHub Actions CI

## System Architecture

```mermaid
flowchart TD
    Client["Web / Mobile Client (React / Flutter)"] -->|HTTPS + JWT| API["Spring Boot REST API (/api/v1)"]
    API --> Security["JwtAuthFilter + Role-Based Access Control"]
    Security --> Services["Service Layer (Order, Billing, Patient, Storage)"]
    Services --> DB[("PostgreSQL 16")]
    Services --> Disk["Local / Volume File Storage (/app/uploads)"]
```

## Database Schema

```mermaid
erDiagram
    USERS {
        bigint id PK
        string full_name
        string email UK
        string role
    }
    PATIENTS {
        bigint id PK
        string full_name
        string phone
        string email
    }
    LAB_TESTS {
        bigint id PK
        string code UK
        string name
        decimal price
    }
    TEST_ORDERS {
        bigint id PK
        bigint patient_id FK
        bigint test_id FK
        string status
        string result_value
    }
    INVOICES {
        bigint id PK
        bigint order_id FK
        bigint patient_id FK
        decimal amount
        string status
    }
    REPORT_DOCUMENTS {
        bigint id PK
        bigint order_id FK
        string file_name
        string storage_path
    }
    PATIENTS ||--o{ TEST_ORDERS : places
    LAB_TESTS ||--o{ TEST_ORDERS : defines
    TEST_ORDERS ||--|| INVOICES : generates
    TEST_ORDERS ||--o{ REPORT_DOCUMENTS : attaches
```

## Folder Structure

```text
src/
├── main/
│   ├── java/com/labcare/lims/
│   │   ├── config/        # Startup data seeder (non-test profile)
│   │   ├── controller/    # REST controllers (/api/v1/*)
│   │   ├── dto/           # Validated request/response records
│   │   ├── exception/     # Centralized @RestControllerAdvice
│   │   ├── model/         # JPA entities and status enums
│   │   ├── repository/    # Spring Data JPA repositories
│   │   ├── security/      # HMAC-SHA256 JWT service & SecurityConfig
│   │   └── service/       # Business logic & transactions
│   └── resources/application.yml
└── test/
    ├── java/com/labcare/lims/LabcareIntegrationTest.java
    └── resources/application-test.yml
```

## Prerequisites

- Java 21+ (or Docker & Docker Compose)
- PostgreSQL 16 (if running locally without Docker)

## Environment Variables

| Variable | Default | Description |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/labcare` | PostgreSQL JDBC URL |
| `DB_USER` | `labcare` | Database username |
| `DB_PASSWORD` | `labcare` | Database password |
| `JWT_SECRET` | *(dev default)* | HMAC-SHA256 signing secret (override in production) |
| `UPLOAD_DIR` | `uploads` | Directory for uploaded lab report files |
| `PORT` | `8080` | HTTP server port |

## Running Locally

### With Docker Compose (Recommended)
```bash
docker compose up --build
```
Check health: `GET http://localhost:8080/api/v1/health`

### With Maven Wrapper
```bash
./mvnw test
./mvnw spring-boot:run
```

## API Documentation

| Area | Endpoints | Access |
|---|---|---|
| Health | `GET /api/v1/health` | Public |
| Auth | `POST /api/v1/auth/register`, `POST /api/v1/auth/login` | Public |
| Patients | `GET/POST /api/v1/patients`, `GET/PUT /api/v1/patients/{id}` | Staff |
| Test Catalog | `GET /api/v1/tests`, `POST /api/v1/tests` | Public / Admin |
| Test Orders | `GET/POST /api/v1/orders`, `PATCH /api/v1/orders/{id}` | Staff / Doctor / Tech |
| Billing | `GET /api/v1/invoices`, `POST /api/v1/invoices/{id}/pay` | Admin / Receptionist |
| Reports | `POST /api/v1/reports/order/{orderId}`, `GET /api/v1/reports/{id}/download` | Authenticated |

## Testing

```bash
./mvnw test
```
Runs `LabcareApplicationTests` and `LabcareIntegrationTest` against an H2 PostgreSQL-mode database (`2` tests passing).

## Security

- Passwords hashed with BCrypt (`BCryptPasswordEncoder`).
- Stateless JWT authentication with role-based `@PreAuthorize` guards.
- File uploads normalize paths and verify target stays within `UPLOAD_DIR`.
- **Note**: Always set a strong `JWT_SECRET` and `DB_PASSWORD` before deploying to production.

## Known Limitations & Future Improvements

- Report files are stored on local disk/Docker volume; S3/object storage can be added for multi-instance scaling.
- Add Flyway/Liquibase migrations to replace `ddl-auto: update` in production.
- Add pagination on list endpoints (`patients`, `orders`, `invoices`).

## License

MIT — see [LICENSE](LICENSE).
