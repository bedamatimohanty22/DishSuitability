# ─── Stage 1: Build ───────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder

WORKDIR /build

# Cache dependency resolution separately from source compilation.
# Only re-downloads when pom.xml changes.
COPY pom.xml .
RUN mvn dependency:go-offline -q

COPY src ./src
RUN mvn package -DskipTests -q

# ─── Stage 2: Runtime ─────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

# Non-root user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

WORKDIR /app

COPY --from=builder /build/target/dish-suitability-1.0.0.jar app.jar

# Document the port (does not publish it — that is docker-compose's job)
EXPOSE 8080

# Use exec form to ensure the JVM is PID 1 and receives OS signals cleanly.
# JVM flags:
#   -XX:+UseContainerSupport   — respect cgroup CPU/memory limits (default in JDK 11+, explicit for clarity)
#   -XX:MaxRAMPercentage=75.0  — let the JVM use up to 75 % of the container's memory for the heap
ENTRYPOINT ["java", \
            "-XX:+UseContainerSupport", \
            "-XX:MaxRAMPercentage=75.0", \
            "-jar", "app.jar"]
