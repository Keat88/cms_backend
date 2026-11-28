# syntax=docker/dockerfile:1

# ===== Build stage =====
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Cache dependencies first
COPY pom.xml .
RUN mvn -B -q -DskipTests dependency:go-offline || mvn -B -q -DskipTests dependency:resolve

# Copy source and build executable Spring Boot jar
COPY src ./src
RUN mvn -B -DskipTests clean package

# ===== Runtime stage =====
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Install curl for optional health/debug tools and create non-root user
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system appuser \
    && useradd --system --gid appuser --create-home --home-dir /home/appuser appuser

COPY --from=build /app/target/*.jar /app/app.jar

# Upload directory for profile/contact images (can be mounted as volume)
RUN mkdir -p /app/uploads && chown -R appuser:appuser /app

ENV JAVA_OPTS=""
EXPOSE 8080

USER appuser

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
