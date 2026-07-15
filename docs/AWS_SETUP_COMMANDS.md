# AWS_SETUP_COMMANDS.md

# AWS Infrastructure Setup

## Configure CLI

``` bash
aws configure
aws sts get-caller-identity
```

## Create ECR Repositories

-   seatmap-service
-   seatmap-consumer

Authenticate Docker:

``` bash
aws ecr get-login-password | docker login --username AWS --password-stdin <ACCOUNT_ID>.dkr.ecr.<REGION>.amazonaws.com
```

## Build & Push Images

``` bash
docker build -t seatmap-service:prod apps/seatmap-service
docker build -t seatmap-consumer:prod apps/seatmap-consumer

docker tag seatmap-service:prod <ECR_URI>/seatmap-service:1.0.0
docker tag seatmap-consumer:prod <ECR_URI>/seatmap-consumer:1.0.0

docker push <ECR_URI>/seatmap-service:1.0.0
docker push <ECR_URI>/seatmap-consumer:1.0.0
```

## ECS

-   Create Cluster
-   Create ecsTaskExecutionRole
-   Register Task Definitions
-   Create ECS Services

## CloudWatch

Create:

-   /ecs/seatmap-service
-   /ecs/seatmap-consumer

## RDS

Create PostgreSQL instance named `modernization`.

## ALB

Create:

-   Target Group
-   Load Balancer
-   Listener

Health check path:

    /actuator/health

## Security

Create security groups for:

-   ECS Service
-   ALB
-   RDS

## Verification

-   ECS tasks healthy
-   ALB responds
-   CloudWatch logs present
-   RDS reachable
