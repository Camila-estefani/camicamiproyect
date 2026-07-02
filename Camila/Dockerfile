# ─────────────────────────────────────────────────────
# Dockerfile - TechStore Backend (Spring Boot)
# Multi-stage: compila con Maven y corre con JRE Alpine
# ─────────────────────────────────────────────────────

# Etapa 1: Build con Maven
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
# Descarga dependencias (cacheado si pom.xml no cambia)
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# Etapa 2: Imagen final liviana
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
