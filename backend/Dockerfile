# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests


# Stage 2: Production
FROM gcr.io/distroless/java21-debian13:nonroot

WORKDIR /app

COPY --from=build --chown=nonroot:nonroot /app/target/shortly-0.0.1-SNAPSHOT.jar app.jar

# Copy Kafka CA certificate
COPY --from=build --chown=nonroot:nonroot /app/src/main/resources/certs/ca.pem /app/certs/ca.pem

EXPOSE 8085

ENV JAVA_TOOL_OPTIONS="-Xms96m -Xmx224m -XX:+UseSerialGC -XX:+ExitOnOutOfMemoryError -Xlog:gc*:stdout:time,uptime,level,tags"

CMD ["app.jar"]