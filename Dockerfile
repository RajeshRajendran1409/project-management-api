# Stage 1: Build the application JAR
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom.xml and download dependencies first (caches layer for faster rebuilds)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and package the JAR
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Lightweight production runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create a non-root user for container security best practices
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
