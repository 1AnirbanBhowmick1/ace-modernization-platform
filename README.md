# IBM ACE Modernization Platform

A cloud-native modernization platform demonstrating how legacy IBM App Connect Enterprise (ACE) integrations can be transformed into containerized, event-driven microservices using Spring Boot, Apache Kafka, Kong API Gateway, PostgreSQL, Docker, and GitHub Actions.

---

# Project Goals

This project demonstrates how a traditional IBM ACE integration can be modernized into a scalable microservices architecture without changing the core business functionality.

The modernization focuses on:

- Containerization using Docker
- API Gateway with Kong
- Event-driven messaging using Apache Kafka
- Spring Boot microservices
- PostgreSQL persistence
- GitHub Actions CI
- AWS-ready deployment architecture

---

# Architecture

```mermaid
flowchart LR

Client["Client Application"]

Kong["Kong API Gateway"]

Producer["Seatmap Service (Spring Boot Producer)"]

United["Mock United Seat Platform"]

Kafka["Apache Kafka"]

Consumer["Seatmap Consumer (Spring Boot Consumer)"]

Postgres["PostgreSQL"]

Client --> Kong

Kong --> Producer

Producer --> United

Producer --> Kafka

Kafka --> Consumer

Consumer --> Postgres
```

---

# Technology Stack

| Component | Technology |
|-----------|------------|
| Language | Java 21 |
| Framework | Spring Boot 3 |
| API Gateway | Kong |
| Messaging | Apache Kafka |
| Database | PostgreSQL |
| Containerization | Docker |
| Orchestration | Docker Compose |
| CI | GitHub Actions |
| Build Tool | Maven |
| Monitoring | Spring Boot Actuator |

---

# Repository Structure

```
ace-modernization-platform
│
├── apps
│   ├── seatmap-service
│   └── seatmap-consumer
│
├── platform
│   ├── kafka
│   ├── kong
│   ├── postgres
│   ├── kubernetes
│   └── monitoring
│
├── docs
│
├── scripts
│
├── docker-compose.yml
│
└── Makefile
```

---

# Running the Platform

Start everything

```bash
make up
```

Stop everything

```bash
make down
```

Restart

```bash
make restart
```

View logs

```bash
make logs
```

---

# Available Services

| Service | URL |
|---------|-----|
| Seatmap Service | http://localhost:8080 |
| Seatmap Consumer | http://localhost:8082 |
| Kong Gateway | http://localhost:8000 |
| Kong Admin | http://localhost:8001 |
| Kafka UI | http://localhost:8081 |
| PostgreSQL | localhost:5432 |

---

# Example API Request

```bash
curl -X POST http://localhost:8080/api/v1/seatmap \
-H "Content-Type: application/json" \
-d '{
  "flightNumber":"UA101",
  "departureDate":"2026-07-15"
}'
```

Example Response

```json
{
  "status":"SUCCESS",
  "message":"Seat map returned from Mock United Seat Platform",
  "correlationId":"xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
}
```

---

# Event Flow

1. Client sends SeatMap request
2. Kong forwards the request
3. Seatmap Service validates the request
4. Mock United Seat Platform returns the response
5. Seatmap Service publishes an event to Kafka
6. Seatmap Consumer consumes the event
7. Consumer stores the request in PostgreSQL

---

# Health Endpoints

Seatmap Service

```
GET /actuator/health
```

Seatmap Consumer

```
GET /actuator/health
```

---

# GitHub Actions

The repository includes a GitHub Actions pipeline that automatically:

- Builds both Spring Boot applications
- Creates production Docker images
- Verifies the project builds successfully on every push and pull request

---

# Production Docker Images

Each application contains:

- Dockerfile.dev for local development
- Dockerfile for production deployments

Production images are built using multi-stage Docker builds.

---

# Current Progress

Completed

- Spring Boot Producer
- Spring Boot Consumer
- Kong API Gateway
- Apache Kafka
- PostgreSQL
- Docker Compose
- GitHub Actions CI
- Environment configuration
- Validation
- Global exception handling
- Health endpoints
- Production Docker images

Upcoming

- Amazon ECR
- Amazon ECS Fargate
- Amazon RDS
- Amazon MSK
- CloudWatch
- CI/CD Deployment
- Infrastructure as Code

---

# License

This project is intended for demonstration and learning purposes.