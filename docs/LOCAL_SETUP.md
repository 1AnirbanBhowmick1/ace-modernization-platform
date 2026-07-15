# LOCAL_SETUP.md

# Local Development Setup

## Prerequisites

Install:

-   Git
-   Java 21 (Temurin)
-   Maven 3.9+
-   Docker Desktop
-   AWS CLI v2
-   IntelliJ IDEA or VS Code (optional)

Verify:

``` bash
git --version
java --version
mvn --version
docker --version
docker compose version
aws --version
```

## Clone Repository

``` bash
git clone <REPOSITORY_URL>
cd ace-modernization-platform
git checkout main
```

## Build

``` bash
cd apps/seatmap-service
mvn clean package

cd ../seatmap-consumer
mvn clean package
```

## Start Platform

``` bash
docker compose up -d
docker compose ps
```

## Health Checks

``` bash
curl http://localhost:8080/actuator/health
curl http://localhost:8082/actuator/health
```

## Test API

``` bash
curl -X POST http://localhost:8080/api/v1/seatmap \
-H "Content-Type: application/json" \
-d '{
  "flightNumber":"UA404",
  "departureDate":"2026-07-18"
}'
```

## Troubleshooting

-   `docker compose logs <service>`
-   `docker compose ps`
-   `docker compose restart`
-   Verify Java and Maven versions.
