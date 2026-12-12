# Stage 1: Build the Spring Boot JAR using Maven and Java 17 (matches pom.xml)
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app

COPY pom.xml .
COPY src ./src
RUN mvn -B clean package

# Stage 2: Runtime image with Eclipse Temurin JRE 17
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=builder /app/target/policy-service-1.0.0.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
