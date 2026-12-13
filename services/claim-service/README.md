# Claim Management Microservice (`claim-service`)

**Project:** Shield Mutual Insurance – AI-Driven Auto Claims Processing Engine  
**Module:** Member 01 – Claim Management Microservice  
**Branch:** `feature/claim-service`

---

## 1. Service Overview

The **Claim Management Microservice** manages the lifecycle of auto insurance claims within the Shield Mutual Insurance platform. It provides RESTful APIs to submit new claims, query claims by UUID or human-readable claim number, update claim details, transition claim statuses (`SUBMITTED`, `UNDER_REVIEW`, `APPROVED`, `REJECTED`, `SETTLED`), and delete claims.

The service persists claim records in a dedicated `claims` table inside the shared Amazon RDS PostgreSQL database (`shieldmutualdb` in `ap-southeast-2`) without modifying or coupling directly to tables owned by other microservices.

---

## 2. Technologies

- **Java:** 21
- **Framework:** Spring Boot 4.2.0 (Spring Web MVC, Spring Data JPA, Jakarta Bean Validation, Spring Boot Actuator)
- **Build Tool:** Apache Maven
- **Database:** PostgreSQL (Amazon RDS) + H2 (in-memory test scope only)
- **Containerization:** Docker (multi-stage build with `maven:3.9-eclipse-temurin-21` and `eclipse-temurin:21-jre`)
- **API Testing:** JUnit 5, Mockito, Spring MockMvc, Postman

---

## 3. Project Structure

```text
services/claim-service/
├── src/
│   ├── main/
│   │   ├── java/com/shieldmutual/claim_service/
│   │   │   ├── ClaimServiceApplication.java
│   │   │   ├── config/
│   │   │   │   └── WebConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── ClaimController.java
│   │   │   │   └── HealthController.java
│   │   │   ├── dto/
│   │   │   │   ├── ClaimRequest.java
│   │   │   │   ├── ClaimResponse.java
│   │   │   │   └── ClaimStatusUpdateRequest.java
│   │   │   ├── entity/
│   │   │   │   ├── Claim.java
│   │   │   │   └── ClaimStatus.java
│   │   │   ├── exception/
│   │   │   │   ├── DuplicateResourceException.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── InvalidClaimStatusException.java
│   │   │   │   └── ResourceNotFoundException.java
│   │   │   ├── repository/
│   │   │   │   └── ClaimRepository.java
│   │   │   └── service/
│   │   │       └── ClaimService.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       ├── java/com/shieldmutual/claim_service/
│       │   ├── ClaimServiceApplicationTests.java
│       │   ├── controller/
│       │   │   └── ClaimControllerTest.java
│       │   └── service/
│       │       └── ClaimServiceTest.java
│       └── resources/
│           └── application.yml
├── .dockerignore
├── .env.example
├── .gitignore
├── Dockerfile
├── pom.xml
└── README.md
```

---

## 4. Database Configuration

- **Shared RDS Endpoint:** `shield-mutual-db.cvo0aoskgr49.ap-southeast-2.rds.amazonaws.com:5432`
- **AWS Region:** `ap-southeast-2`
- **Database Name:** `shieldmutualdb`
- **Dedicated Table:** `claims`
- **Schema Strategy:** `spring.jpa.hibernate.ddl-auto=update` (creates/updates the `claims` table safely without dropping or altering other services' tables).
- **Decoupled Microservice Design:** References `policyNumber` as a validated string column (`VARCHAR(50)`) rather than adding cross-service foreign key constraints to `policies`.

### `claims` Table Columns

| Column | Java Field | Type | Constraints |
|---|---|---|---|
| `id` | `id` | `UUID` | Primary Key, Not Null |
| `claim_number` | `claimNumber` | `VARCHAR(50)` | Unique, Not Null (auto-generated as `CLM-YYYYMMDD-XXXXXXXX` if omitted) |
| `policy_number` | `policyNumber` | `VARCHAR(50)` | Not Null |
| `customer_name` | `customerName` | `VARCHAR(150)` | Not Null |
| `description` | `description` | `VARCHAR(2000)` | Not Null |
| `incident_date` | `incidentDate` | `DATE` | Not Null, Past or Present |
| `claim_amount` | `claimAmount` | `NUMERIC(12,2)` | Not Null, `>= 0.01` |
| `status` | `status` | `VARCHAR(30)` | Not Null (`SUBMITTED`, `UNDER_REVIEW`, `APPROVED`, `REJECTED`, `SETTLED`) |
| `created_at` | `createdAt` | `TIMESTAMP` | Not Null, Immutable |
| `updated_at` | `updatedAt` | `TIMESTAMP` | Not Null |

---

## 5. Environment Variables

Never commit real credentials. Configure runtime credentials using environment variables:

| Variable | Required | Default | Description |
|---|---|---|---|
| `DB_PASSWORD` | **Yes** | *(none)* | Password for the shared RDS PostgreSQL user |
| `DB_URL` | No | `jdbc:postgresql://shield-mutual-db.cvo0aoskgr49.ap-southeast-2.rds.amazonaws.com:5432/shieldmutualdb?sslmode=require` | JDBC connection URL |
| `DB_USERNAME` | No | `shieldadmin` | PostgreSQL username |
| `SERVER_PORT` | No | `8080` | HTTP server port (set to e.g. `8081` if running multiple services locally on one host) |
| `JPA_DDL_AUTO` | No | `update` | Hibernate DDL mode |
| `JPA_SHOW_SQL` | No | `true` | Log SQL statements |

---

## 6. REST API Endpoints

Base path: `/api/claims`

| # | Method | Endpoint | Success Status | Description |
|---|---|---|---|---|
| 1 | `GET` | `/api/claims/health` | `200 OK` | Service health check |
| 2 | `POST` | `/api/claims` | `201 Created` | Submit a new claim (`status` defaults to `SUBMITTED`) |
| 3 | `GET` | `/api/claims` | `200 OK` | List all claims (newest first) |
| 4 | `GET` | `/api/claims/{id}` | `200 OK` | Get a claim by UUID |
| 5 | `GET` | `/api/claims/number/{claimNumber}` | `200 OK` | Get a claim by unique claim number |
| 6 | `PUT` | `/api/claims/{id}` | `200 OK` | Update claim details |
| 7 | `PATCH` | `/api/claims/{id}/status` | `200 OK` | Update claim status |
| 8 | `DELETE` | `/api/claims/{id}` | `200 OK` | Delete a claim by UUID |

### Example Requests & Responses

#### 1. Health Check — `GET /api/claims/health`

**Response (`200 OK`):**
```json
{
  "service": "claim-service",
  "serviceName": "Claim Management Service",
  "status": "UP",
  "message": "Claim Management Microservice is running successfully"
}
```

#### 2. Create Claim — `POST /api/claims`

**Request Body:**
```json
{
  "policyNumber": "POL-10001",
  "customerName": "Kasun Perera",
  "description": "Rear bumper collision at traffic intersection",
  "incidentDate": "2026-12-01",
  "claimAmount": 125000.50
}
```

**Response (`201 Created`):**
```json
{
  "id": "8f29e32c-414b-45c4-b08c-25614a353129",
  "claimNumber": "CLM-20261212-9A4B7C1E",
  "policyNumber": "POL-10001",
  "customerName": "Kasun Perera",
  "description": "Rear bumper collision at traffic intersection",
  "incidentDate": "2026-12-01",
  "claimAmount": 125000.50,
  "status": "SUBMITTED",
  "createdAt": "2026-12-12T23:55:10.123456",
  "updatedAt": "2026-12-12T23:55:10.123456"
}
```

#### 3. Update Claim — `PUT /api/claims/{id}`

**Request Body:**
```json
{
  "policyNumber": "POL-10001",
  "customerName": "Kasun Perera",
  "description": "Rear bumper and tail-light replacement after assessor inspection",
  "incidentDate": "2026-12-01",
  "claimAmount": 148500.00
}
```

#### 4. Update Claim Status — `PATCH /api/claims/{id}/status`

Allowed statuses: `SUBMITTED`, `UNDER_REVIEW`, `APPROVED`, `REJECTED`, `SETTLED`.

**Request Body:**
```json
{
  "status": "UNDER_REVIEW"
}
```

**Response (`200 OK`):**
```json
{
  "id": "8f29e32c-414b-45c4-b08c-25614a353129",
  "claimNumber": "CLM-20261212-9A4B7C1E",
  "policyNumber": "POL-10001",
  "customerName": "Kasun Perera",
  "description": "Rear bumper and tail-light replacement after assessor inspection",
  "incidentDate": "2026-12-01",
  "claimAmount": 148500.00,
  "status": "UNDER_REVIEW",
  "createdAt": "2026-12-12T23:55:10.123456",
  "updatedAt": "2026-12-12T23:58:42.654321"
}
```

#### 5. Delete Claim — `DELETE /api/claims/{id}`

**Response (`200 OK`):**
```json
{
  "message": "Claim deleted successfully",
  "id": "8f29e32c-414b-45c4-b08c-25614a353129"
}
```

#### 6. Validation Error Example (`400 Bad Request`)

```json
{
  "timestamp": "2026-12-12T23:59:01.102938",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": {
    "policyNumber": "Policy number is required",
    "incidentDate": "Incident date cannot be in the future",
    "claimAmount": "Claim amount must be greater than zero"
  }
}
```

---

## 7. How to Run Locally

### Prerequisites
- **Java 21** (e.g. Eclipse Temurin JDK 21)
- **Apache Maven 3.9+**
- Network access to the shared AWS RDS PostgreSQL instance (your IP allowed on port `5432` in the RDS Security Group)

### Run Tests & Build JAR

Tests use an isolated in-memory H2 database (`src/test/resources/application.yml`), so no RDS password is needed during testing. You can use either `mvn` or the included Maven Wrapper (`.\mvnw.cmd` / `./mvnw`):

```powershell
cd services/claim-service
.\mvnw.cmd clean test
.\mvnw.cmd clean package
```

### Start the Service Against Shared RDS

Spring Boot is configured (`spring.config.import: optional:file:.env[.properties]`) to automatically load a local gitignored `.env` file if present, or OS environment variables:

**Windows PowerShell:**
```powershell
cd services/claim-service
# Either place DB_URL, DB_USERNAME, DB_PASSWORD in services/claim-service/.env (copied from .env.example)
# OR export in shell:
$env:DB_PASSWORD="your_actual_rds_password"
.\mvnw.cmd spring-boot:run
```

**Linux / macOS Bash:**
```bash
cd services/claim-service
export DB_PASSWORD="your_actual_rds_password"
mvn spring-boot:run
```

Verify health check: `http://localhost:8080/api/claims/health`

---

## 8. Docker Build & Run Instructions

### Build the Docker Image

From `services/claim-service/`:

```powershell
cd services/claim-service
docker build -t shield-claim-service:1.0 .
```

### Run the Docker Container

```powershell
docker run -d `
  --name shield-claim-container `
  -p 8080:8080 `
  -e DB_PASSWORD="your_actual_rds_password" `
  shield-claim-service:1.0
```

> **Port Coordination Tip:** Inside Docker, each microservice listens on container port `8080`. If you run multiple microservice containers simultaneously on the same host machine, map a distinct host port (for example `-p 8081:8080` for `claim-service`, `8082` for `policy-service`, etc.).

Check container logs:
```powershell
docker logs -f shield-claim-container
```

Stop and remove container:
```powershell
docker stop shield-claim-container
docker rm shield-claim-container
```

---

## 9. Postman Testing Instructions

1. **Health Check:** Send `GET http://localhost:8080/api/claims/health` → expect `200 OK` with `"status": "UP"`.
2. **Create Claim:** Send `POST http://localhost:8080/api/claims` with header `Content-Type: application/json` and the sample JSON body above → expect `201 Created`. Copy the returned `id` and `claimNumber`.
3. **List All Claims:** Send `GET http://localhost:8080/api/claims` → expect `200 OK` containing your created claim.
4. **Get Claim by ID:** Send `GET http://localhost:8080/api/claims/{id}` → expect `200 OK`.
5. **Get Claim by Claim Number:** Send `GET http://localhost:8080/api/claims/number/{claimNumber}` → expect `200 OK`.
6. **Update Claim Details:** Send `PUT http://localhost:8080/api/claims/{id}` with updated `description` and `claimAmount` → expect `200 OK` and an updated `updatedAt` timestamp.
7. **Update Claim Status:** Send `PATCH http://localhost:8080/api/claims/{id}/status` with `{"status": "UNDER_REVIEW"}` → expect `200 OK` with `"status": "UNDER_REVIEW"`.
8. **Validation & Error Checks:**
   - `POST /api/claims` with negative `claimAmount` or future `incidentDate` → expect `400 Bad Request`.
   - `PATCH /api/claims/{id}/status` with `{"status": "INVALID"}` → expect `400 Bad Request`.
   - `POST /api/claims` with an existing `"claimNumber"` → expect `409 Conflict`.
   - `GET /api/claims/00000000-0000-0000-0000-000000000000` → expect `404 Not Found`.
9. **Delete Claim:** Send `DELETE http://localhost:8080/api/claims/{id}` → expect `200 OK`, then repeat `GET /api/claims/{id}` → expect `404 Not Found`.
