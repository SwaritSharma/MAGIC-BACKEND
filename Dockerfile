# Stage 1: Build JAR using Maven
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /build

# Cache dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Compile and package the application
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime using a lightweight JRE image
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Copy built artifact from builder stage
COPY --from=builder /build/target/*.jar app.jar

# Expose standard port and set run entrypoint
EXPOSE 8080
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
