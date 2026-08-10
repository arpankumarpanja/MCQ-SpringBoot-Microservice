# Stage 1: Build
FROM maven:3.9.4-eclipse-temurin-17 AS builder
WORKDIR /app
# Copy the whole project so Maven can resolve the parent POM and common-module
COPY . .
# Build only this module and its dependencies (-am = also make dependencies)
RUN mvn clean package -pl execution-service -am -DskipTests

# Stage 2: Run
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /app/execution-service/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
