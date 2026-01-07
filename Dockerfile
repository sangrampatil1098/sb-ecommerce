# --- BUILD STAGE ---
# Use an official Maven image with a JDK for building
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy the pom.xml file and download dependencies to leverage Docker's cache
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy the rest of the source code and build the application
COPY src ./src
RUN mvn package -DskipTests

# --- PACKAGE STAGE ---
# Use a lightweight JRE base image for running the application
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy the JAR file built in the 'build' stage to the new stage
COPY --from=build /app/target/*.jar app.jar

# Expose the port your application runs on (commonly 8080 for Spring Boot)
EXPOSE 8080

# Define the command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]