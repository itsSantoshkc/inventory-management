# Stage 1: Build the application with Maven
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app

# Cache dependencies first (better layer caching)
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copy source and build the jar
COPY src ./src
RUN mvn package -DskipTests -q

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
