# Office Environment Setup Guide

## IBM ACE Modernization Platform

This document describes how to recreate the complete development and AWS environment on the office laptop and office AWS account.

---

# Overview

Current Status

Development Environment

- Personal MacBook
- Docker Desktop
- Java 21
- Maven
- AWS CLI
- Git

AWS Environment

- Amazon ECS
- Amazon ECR
- Amazon RDS PostgreSQL
- Application Load Balancer
- CloudWatch Logs
- IAM Roles
- Security Groups

The goal of this guide is to recreate the same setup in the office environment.

---

# Prerequisites

## Office Laptop

Install the following software.

### Git

Verify

```bash
git --version
```

---

### Java 21

Verify

```bash
java --version
```

---

### Maven

Verify

```bash
mvn --version
```

---

### Docker Desktop

Verify

```bash
docker --version

docker compose version
```

---

### AWS CLI v2

Verify

```bash
aws --version
```

---

### Optional Tools

Recommended

- IntelliJ IDEA
- VS Code
- Postman
- pgAdmin
- Kafka UI

---

# Clone Repository

```bash
git clone <repository-url>

cd ace-modernization-platform
```

---

# Configure AWS CLI

Login using the office AWS account.

```bash
aws configure
```

Example

AWS Access Key

AWS Secret Key

Region

```
ap-south-1
```

Verify

```bash
aws sts get-caller-identity
```

---

# Build Applications

Seatmap Service

```bash
cd apps/seatmap-service

mvn clean package
```

Seatmap Consumer

```bash
cd ../seatmap-consumer

mvn clean package
```

---

# Local Development

Start Docker platform

```bash
docker compose up -d
```

Verify

```bash
docker compose ps
```

---

Health Checks

Seatmap Service

```bash
curl http://localhost:8080/actuator/health
```

Seatmap Consumer

```bash
curl http://localhost:8082/actuator/health
```

---

# Office AWS Setup

## Step 1

Create ECR repositories

```
seatmap-service
seatmap-consumer
```

---

## Step 2

Authenticate Docker

```bash
aws ecr get-login-password \
| docker login \
--username AWS \
--password-stdin <account>.dkr.ecr.ap-south-1.amazonaws.com
```

---

## Step 3

Build Production Images

Seatmap Service

```bash
docker build \
-t seatmap-service:prod \
apps/seatmap-service
```

Seatmap Consumer

```bash
docker build \
-t seatmap-consumer:prod \
apps/seatmap-consumer
```

---

## Step 4

Push Images

Tag images

Push to ECR

Verify images exist.

---

## Step 5

Create CloudWatch Log Groups

```
/ecs/seatmap-service

/ecs/seatmap-consumer
```

---

## Step 6

Create IAM Roles

Create

```
ecsTaskExecutionRole
```

Attach

AmazonECSTaskExecutionRolePolicy

---

## Step 7

Create ECS Cluster

```
ace-modernization-cluster
```

---

## Step 8

Create Security Groups

Service

ALB

RDS

---

## Step 9

Create Amazon RDS PostgreSQL

Database

```
modernization
```

Username

```
postgres
```

Configure

- Security Group
- VPC
- Public Access (development only)

---

## Step 10

Create Application Load Balancer

Configure

- Target Group
- Listener
- Health Check

Health Endpoint

```
/actuator/health
```

---

## Step 11

Register ECS Task Definitions

Service

Consumer

Update

- ECR Image URI
- RDS Endpoint
- Environment Variables

---

## Step 12

Deploy ECS Services

Seatmap Service

Seatmap Consumer

---

## Step 13

Verify Deployment

ALB

```
curl http://<alb>/actuator/health
```

CloudWatch

Verify logs.

RDS

Verify data.

---

# Files Requiring Environment Changes

The following files contain account-specific values.

```
aws/ecs/seatmap-service-task.json

aws/ecs/seatmap-consumer-task.json

README.md
```

Replace

AWS Account ID

```
562931631287
```

with the office account ID.

---

Replace

ECR Repository URI

Replace

RDS Endpoint

Replace

Security Group IDs

Replace

Subnet IDs

Replace

VPC ID

---

# Environment Variables

Update

```
SPRING_DATASOURCE_URL

SPRING_DATASOURCE_USERNAME

SPRING_DATASOURCE_PASSWORD

KAFKA_BOOTSTRAP_SERVERS
```

---

# Current Limitation

Amazon MSK could not be provisioned in the personal AWS account because of:

```
SubscriptionRequiredException
```

If Amazon MSK is available in the office AWS account, replace the local Kafka bootstrap server with the Amazon MSK bootstrap brokers.

No application code changes are required.

---

# Validation Checklist

Development

- Java Installed

- Maven Installed

- Docker Installed

- AWS CLI Installed

Application

- Builds Successfully

- Docker Images Build

Infrastructure

- ECR

- ECS

- ALB

- CloudWatch

- RDS

Verification

- Health Endpoint

- API Invocation

- Kafka Processing

- Database Persistence

---

# Cleanup

To avoid unnecessary AWS charges

Delete

- ECS Services

- ECS Cluster

- ALB

- Target Group

- RDS Instance

- CloudWatch Logs (optional)

- ECR Images (optional)

---

# Architecture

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

Future Production

```
Application Load Balancer

↓

Amazon ECS

↓

Amazon MSK

↓

Amazon ECS Consumer

↓

Amazon RDS
```
