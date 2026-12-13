# Shield Mutual Insurance – Auto Claims Processing Engine

Distributed microservices system for **Shield Mutual Insurance** (OUSL Cloud Computing Group Mini-Project), built with Java 21, Spring Boot, Maven, Docker Compose, AWS RDS PostgreSQL, and AWS S3.

---

## System Architecture

```mermaid
flowchart LR
    Client["Postman / Client"]

    Policy["Policy Service\n:8082 -> 8082"]
    Claim["Claim Service\n:8081 -> 8080"]
    Image["Image Service\n:8083 -> 8080"]
    Damage["Damage Assessment Service\n:8084 -> 8080"]
    Notification["Notification Service\n:8085 -> 8080"]

    RDS[("AWS RDS PostgreSQL 17.12\nshieldmutualdb\n(policies, claims, image_metadata,\ndamage_assessments, notifications)")]
    S3[("AWS S3\nshield-mutual-image-storage-mp\n(ap-southeast-2)")]

    Client --> Policy
    Client --> Claim
    Client --> Image
    Client --> Damage
    Client --> Notification

    Claim -->|"GET /api/policies (validate policyNumber)"| Policy
    Image -->|"GET /api/claims/... (validate claimId)"| Claim
    Damage -->|"GET /api/claims/... (validate claimId)"| Claim
    Damage -->|"GET /api/images/... (verify image ref)"| Image
    Notification -->|"GET /api/claims/... (validate claimId)"| Claim

    Policy --> RDS
    Claim --> RDS
    Image --> RDS
    Damage --> RDS
    Notification --> RDS

    Image --> S3
```

---

## Microservices Overview

| # | Service | Directory | Host → Container Port | Database Table | Responsibility |
|---|---|---|---|---|---|
| 1 | **Policy Management** | `services/policy-service/` | `8082:8082` | `policies` | Manages insurance policies and policy numbers. |
| 2 | **Claim Management** | `services/claim-service/` | `8081:8080` | `claims` | Manages auto insurance claims; validates `policyNumber` via Policy Service. |
| 3 | **Image Management** | `services/image-service/` | `8083:8080` | `image_metadata` | Validates and uploads claim images to AWS S3; stores metadata in RDS; validates `claimId` via Claim Service. |
| 4 | **Damage Assessment** | `services/damage-assessment-service/` | `8084:8080` | `damage_assessments` | Stores damage assessment records, severity, and estimated costs; validates `claimId` and `imageId` references. |
| 5 | **Notification Management** | `services/notification-service/` | `8085:8080` | `notifications` | Stores and tracks claim notification records (`PENDING`, `SENT`, etc.); validates `claimId` via Claim Service. |

---

## Database Architecture

All five microservices share a single **AWS RDS PostgreSQL** instance (`shieldmutualdb` in `ap-southeast-2`, SSL required via `sslmode=require`), with each service owning its dedicated table:
- `policies` (managed with `ddl-auto: none`)
- `claims`
- `image_metadata`
- `damage_assessments`
- `notifications`

---

## Environment Variables

Copy `.env.example` to `.env` in the repository root (`.env` is git-ignored; never commit real passwords or AWS keys):

```env
DB_URL=jdbc:postgresql://shield-mutual-db.cvo0aoskgr49.ap-southeast-2.rds.amazonaws.com:5432/shieldmutualdb?sslmode=require
DB_USERNAME=shieldadmin
DB_PASSWORD=your_rds_password_here

AWS_REGION=ap-southeast-2
AWS_ACCESS_KEY_ID=your_aws_access_key_id
AWS_SECRET_ACCESS_KEY=your_aws_secret_access_key
```

---

## Running with Docker Compose

```powershell
# Build and start all five microservices
docker compose up -d --build

# Check container status and health checks
docker compose ps

# View logs for a specific service
docker compose logs -f claim-service

# Stop all five containers
docker compose down
```

---

## REST API Endpoints

### 1. Policy Service (`http://localhost:8082`)
- `GET /api/policies/health`
- `GET /api/policies`
- `GET /api/policies/{id}`
- `POST /api/policies`
- `PUT /api/policies/{id}`
- `DELETE /api/policies/{id}`

### 2. Claim Service (`http://localhost:8081`)
- `GET /api/claims/health`
- `POST /api/claims`
- `GET /api/claims`
- `GET /api/claims/{id}`
- `GET /api/claims/number/{claimNumber}`
- `PUT /api/claims/{id}`
- `PATCH /api/claims/{id}/status`
- `DELETE /api/claims/{id}`

### 3. Image Service (`http://localhost:8083`)
- `GET /api/images/health`
- `POST /api/images/upload` (`multipart/form-data`: `claimId`, `file`)
- `GET /api/images/claim/{claimId}`
- `GET /api/images/{id}`

### 4. Damage Assessment Service (`http://localhost:8084`)
- `GET /api/assessments/health`
- `POST /api/assessments`
- `GET /api/assessments`
- `GET /api/assessments/{id}`
- `GET /api/assessments/claim/{claimId}`
- `PUT /api/assessments/{id}`
- `PATCH /api/assessments/{id}/status`
- `DELETE /api/assessments/{id}`

### 5. Notification Service (`http://localhost:8085`)
- `GET /api/notifications/health`
- `POST /api/notifications`
- `GET /api/notifications`
- `GET /api/notifications/{id}`
- `GET /api/notifications/claim/{claimId}`
- `PATCH /api/notifications/{id}/status`
- `DELETE /api/notifications/{id}`
