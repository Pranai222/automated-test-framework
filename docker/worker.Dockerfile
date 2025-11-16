# ============================
# Stage 1: Build the Maven project
# ============================
FROM maven:3.9.4-eclipse-temurin-17 AS builder
WORKDIR /app

# Copy the entire multi-module project
COPY . .

# Build ONLY the worker module
RUN mvn -pl test-runner-worker -am clean package -DskipTests

# ============================
# Stage 2: Run the Spring Boot app
# ============================
FROM eclipse-temurin:17-jdk
WORKDIR /app

COPY --from=builder /app/test-runner-worker/target/test-runner-worker-0.0.1-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
