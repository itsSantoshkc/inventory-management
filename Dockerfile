# Stage 1: Build the application with Maven
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app

# Cache dependencies first (better layer caching)
COPY pom.xml .
RUN set -eo pipefail; \
  retry() { \
    local n=0; \
    until [ "$n" -ge 5 ]; do \
      "$@" && return 0; \
      n=$((n+1)); \
      echo "Maven command failed (attempt $n/5), retrying in 15s..."; \
      sleep 15; \
    done; \
    return 1; \
  }; \
  retry mvn dependency:go-offline --batch-mode --no-transfer-progress -q

# Copy source and build the jar
COPY src ./src
RUN set -eo pipefail; \
  retry() { \
    local n=0; \
    until [ "$n" -ge 5 ]; do \
      "$@" && return 0; \
      n=$((n+1)); \
      echo "Maven command failed (attempt $n/5), retrying in 15s..."; \
      sleep 15; \
    done; \
    return 1; \
  }; \
  retry mvn package -DskipTests --batch-mode --no-transfer-progress -q

# Stage 2: Run the application with a slim JRE
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the built jar from the builder stage
COPY --from=builder /app/target/inventory-management-0.0.1-SNAPSHOT.jar app.jar

# Copy the SQLite database file so the app works out of the box
COPY inventory.db .

# Port the Spring Boot app listens on
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
