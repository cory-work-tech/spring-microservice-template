# This Dockerfile ASSUMES you have already run 'mvn clean install' locally.
# It does NOT run Maven.

# Start from a minimal Java runtime.
FROM eclipse-temurin:21-jre-alpine

# Set a working directory in the container.
WORKDIR /app

# Copy the JAR file that was already created by your local Maven build.
# This path is relative to the project root, where docker-compose runs.
COPY user-service/target/user-service-*.jar app.jar

# Expose the service's port.
EXPOSE 8081

# The command to run the application.
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
