FROM maven:3.9.11-eclipse-temurin-21 AS builder

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
COPY schemas ./schemas
COPY samples ./samples

RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

RUN mkdir -p /app/schemas /app/samples

COPY --from=builder /app/target/*.jar app.jar
COPY --from=builder /app/schemas/ /app/schemas/
COPY --from=builder /app/samples/ /app/samples/

ENV DAFFODIL_SCHEMA=/app/schemas/CYO_SMPREQ.xsd
ENV DAFFODIL_RESPONSE_SCHEMA=/app/schemas/CYO_SMPRES.xsd
ENV DAFFODIL_SAMPLES_DIR=/app/samples
ENV SEATMAP_API_URL=mock

EXPOSE 8080

ENTRYPOINT ["java","-jar","app.jar"]
