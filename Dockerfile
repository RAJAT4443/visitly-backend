# ============================================================
# Stage 1: Build the JAR
# ============================================================
# Use non-Alpine image for Apple Silicon (arm64) compatibility
FROM maven:3.9.5-eclipse-temurin-17 AS build

WORKDIR /app

# Copy POM first (caches dependencies separately from source)
COPY pom.xml .
RUN mvn dependency:go-offline -B -q

# Copy source and build
COPY src ./src
RUN mvn -DskipTests package -B -q

# ============================================================
# Stage 2: Run with minimal JRE
# ============================================================
# Use non-Alpine image for Apple Silicon (arm64) compatibility
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copy the built JAR from stage 1
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
