# Damage Assessment Service

Member 04 microservice for **Shield Mutual Insurance – Auto Claims Processing Engine**.
Stores and manages vehicle damage assessment records linked to claims (`claimId`) and uploaded images (`imageId`) in the shared AWS RDS PostgreSQL database (`damage_assessments` table).

## Tech Stack
- Java 21, Spring Boot 4.2.0, Maven
- Spring WebMVC, Spring Data JPA, Bean Validation, Spring Boot Actuator
- PostgreSQL (AWS RDS)
- Docker

## Environment Variables
- `DB_URL` – PostgreSQL JDBC URL (with `?sslmode=require`)
- `DB_USERNAME` – Database username
- `DB_PASSWORD` – Database password (never hardcoded or committed)

## REST Endpoints
- `GET /api/assessments/health`
- `POST /api/assessments`
- `GET /api/assessments`
- `GET /api/assessments/{id}`
- `GET /api/assessments/claim/{claimId}`
- `PUT /api/assessments/{id}`
- `PATCH /api/assessments/{id}/status`
- `DELETE /api/assessments/{id}`

## Build & Run (Docker)
```powershell
docker build -t shield-damage-assessment-service:1.0 .
docker run -d --name shield-damage-assessment-container -p 8084:8080 -e DB_PASSWORD="<YOUR_PASSWORD>" shield-damage-assessment-service:1.0
```
