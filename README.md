# ACE Modernization Platform

A cloud-native modernization accelerator demonstrating how legacy IBM App Connect Enterprise (ACE) integrations can be transformed into containerized Java microservices running on AWS.

---

# Overview

This project demonstrates the modernization of an IBM ACE integration flow into a scalable cloud-native architecture using:

- Java 21
- Spring Boot 3
- Apache Kafka
- PostgreSQL
- Docker
- Amazon ECS Fargate
- Amazon ECR
- Amazon RDS
- Application Load Balancer
- CloudWatch
- GitHub Actions

The goal is to show how a traditional integration platform can evolve into independently deployable microservices following modern cloud architecture.

---

# Modernization Journey

Legacy Architecture

```
IBM ACE
   │
   ▼
ESQL
   │
   ▼
HTTP / MQ
   │
   ▼
Downstream Services
```

Modernized Architecture

```
                Client
                   │
                   ▼
        Application Load Balancer
                   │
                   ▼
        Seatmap Service (Spring Boot)
                   │
                   ▼
              Apache Kafka
                   │
                   ▼
        Seatmap Consumer Service
                   │
                   ▼
        PostgreSQL / Amazon RDS
```

---

# Current Architecture

## Local Development

```
                 Docker

 Seatmap Service
        │
        ▼
     Kafka
        │
        ▼
 Seatmap Consumer
        │
        ▼
 Amazon RDS PostgreSQL
```

## AWS Deployment

```
                 Internet
                     │
                     ▼
        Application Load Balancer
                     │
                     ▼
           Amazon ECS Fargate
                     │
                     ▼
          Seatmap Service Container

             Amazon CloudWatch
                     │

             Amazon ECR Images

             Amazon RDS PostgreSQL
```

---

# Technology Stack

| Category | Technology |
|----------|------------|
| Language | Java 21 |
| Framework | Spring Boot 3 |
| Messaging | Apache Kafka |
| Database | PostgreSQL / Amazon RDS |
| Build Tool | Maven |
| Containers | Docker |
| Orchestration | Amazon ECS Fargate |
| Image Registry | Amazon ECR |
| Load Balancer | AWS Application Load Balancer |
| Logging | CloudWatch Logs |
| CI | GitHub Actions |

---

# Features

- REST APIs using Spring Boot
- Bean Validation
- Global Exception Handling
- Kafka Producer
- Kafka Consumer
- Correlation ID propagation
- PostgreSQL persistence
- Docker multi-stage builds
- Health endpoints
- Cloud-native configuration
- ECS deployment
- ALB integration
- CloudWatch logging

---

# AWS Components

Implemented

- Amazon ECS Fargate
- Amazon ECR
- Amazon RDS PostgreSQL
- Application Load Balancer
- CloudWatch Logs
- IAM Roles
- Security Groups

Planned

- Amazon MSK
- OpenSearch
- Terraform
- GitHub Actions CD Pipeline

---

# Repository Structure

```
apps/
    seatmap-service/
    seatmap-consumer/

platform/
    kong/
    kafka/
    postgres/
    monitoring/
    kubernetes/

aws/
    ecs/
    msk/

.github/
    workflows/

docs/
```

---

# Running Locally

Start the platform

```bash
docker compose up -d
```

Health check

```bash
curl http://localhost:8080/actuator/health
```

Invoke API

```bash
curl -X POST http://localhost:8080/api/v1/seatmap \
-H "Content-Type: application/json" \
-d '{
  "flightNumber":"UA404",
  "departureDate":"2026-07-18"
}'
```

---

# GitHub Actions

Every push to **main** performs:

- Build Seatmap Service
- Build Seatmap Consumer
- Build Docker Images

---

# Current Status

| Component | Status |
|-----------|--------|
| Spring Boot Services | ✅ |
| Docker | ✅ |
| Kafka | ✅ |
| PostgreSQL | ✅ |
| Amazon RDS | ✅ |
| Amazon ECS | ✅ |
| Amazon ECR | ✅ |
| Application Load Balancer | ✅ |
| CloudWatch Logs | ✅ |
| GitHub Actions CI | ✅ |
| Amazon MSK | Planned* |
| Terraform | Planned |

---

# Amazon MSK

The application has been designed so Kafka bootstrap servers are externally configurable.

The production architecture is intended to use Amazon MSK.

During implementation, Amazon MSK provisioning could not be demonstrated because the AWS account returned:

```
SubscriptionRequiredException
The AWS Access Key Id needs a subscription for the service
```

As a result, Apache Kafka is currently deployed locally for development while all remaining infrastructure components have been successfully deployed to AWS.

Replacing local Kafka with Amazon MSK only requires infrastructure changes and environment configuration.

---

# Future Enhancements

- Amazon MSK
- Terraform Infrastructure as Code
- GitHub Actions CD
- OpenSearch Integration
- Distributed Tracing
- Prometheus & Grafana
- Kubernetes Deployment
- Blue/Green Deployments

---

# Author

Anirban Bhowmick

Senior Software Engineer

IBM ACE Modernization Platform