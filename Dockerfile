# Stage 1: Build the application with Maven
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app

# Cache dependencies first (better layer caching)
COPY pom.xml .
COPY settings.xml /root/.m2/settings.xml
RUN for i in 1 2 3 4 5; do \
      mvn dependency:go-offline --batch-mode --no-transfer-progress -q -s /root/.m2/settings.xml && break; \
      if [ "$i" -eq 5 ]; then \
        echo "Maven dependency resolution failed after 5 attempts"; \
        exit 1; \
      fi; \
      echo "Maven dependency resolution failed (attempt $i/5), retrying in 15s..."; \
      sleep 15; \
    done

# Copy source and build the jar
COPY src ./src
RUN for i in 1 2 3 4 5; do \
      mvn package -DskipTests --batch-mode --no-transfer-progress -q -s /root/.m2/settings.xml && break; \
      if [ "$i" -eq 5 ]; then \
        echo "Maven package failed after 5 attempts"; \
        exit 1; \
      fi; \
      echo "Maven package failed (attempt $i/5), retrying in 15s..."; \
      sleep 15; \
    done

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
