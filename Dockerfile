# -------- Stage 1: Build Stage --------
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom.xml and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy full project
COPY src ./src

# Build the app
RUN mvn clean package -DskipTests

# -------- Stage 2: Run Stage --------
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app

# Copy jar from previous stage
COPY --from=build /app/target/webapp-0.0.1-SNAPSHOT.jar app.jar

# Expose port (same as your app, like 8080)
EXPOSE 8080

# Run the jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
