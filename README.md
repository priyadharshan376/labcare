# LabCare — Laboratory Information Management System (LIMS)

A RESTful Laboratory Information Management System built with **Java**, **Spring Boot**, **Spring Security (JWT + RBAC)**, **PostgreSQL**, and **Docker**.

## Architecture

```
Flutter / React Client
        │
        ▼
Java Spring Boot REST API (/api/v1)
  ├── JWT Authentication & Role-Based Access Control (Admin, Doctor, Technician, Receptionist, Patient)
  ├── Patient Registry & Search
  ├── Lab Test Catalog & Order Lifecycle (ORDERED -> COMPLETED -> VERIFIED)
  ├── Automated Billing & Invoice Payment Tracking
  └── Report Document Upload & Download
        │
        ├──► PostgreSQL (Patients, Tests, Orders, Invoices, Users)
        └──► File Storage (Lab Reports & Documents)
```

## Tech Stack

- **Backend:** Java 21, Spring Boot, Spring Web, Spring Data JPA, Spring Security, Bean Validation
- **Database:** PostgreSQL 16 (H2 in-memory for tests)
- **Infrastructure:** Docker, Docker Compose, GitHub Actions CI

## Quick Start

### Run with Docker Compose (Recommended)
```bash
docker compose up --build
```
The API will be available at `http://localhost:8080/api/v1/health`.

### Run Locally with Maven Wrapper
```bash
./mvnw test
./mvnw spring-boot:run
```

## Key API Endpoints

| Area | Endpoint | Access |
|---|---|---|
| Health | `GET /api/v1/health` | Public |
| Auth | `POST /api/v1/auth/register`, `POST /api/v1/auth/login` | Public |
| Patients | `GET /api/v1/patients`, `POST /api/v1/patients`, `PUT /api/v1/patients/{id}` | Staff |
| Test Catalog | `GET /api/v1/tests`, `POST /api/v1/tests` | Public / Admin |
| Test Orders | `GET /api/v1/orders`, `POST /api/v1/orders`, `PATCH /api/v1/orders/{id}` | Staff / Doctor / Tech |
| Billing | `GET /api/v1/invoices`, `POST /api/v1/invoices/{id}/pay` | Admin / Receptionist |
| Reports | `POST /api/v1/reports/order/{orderId}`, `GET /api/v1/reports/{id}/download` | Authenticated |

## Default Seeded Accounts (Dev Mode)

- **Admin:** `admin@labcare.local` / `Admin@123`
- **Doctor:** `doctor@labcare.local` / `Doctor@123`
- **Technician:** `tech@labcare.local` / `Tech@123`
- **Receptionist:** `reception@labcare.local` / `Reception@123`
