# This Dockerfile ASSUMES you have run 'mvn clean install' locally.
# It does NOT build the project.

# Use a minimal Java runtime image
FROM eclipse-temurin:21-jre-alpine

# Set a working directory
WORKDIR /app

# Copy the JAR that was ALREADY BUILT by your local Maven.
# The path is relative to the project root.
COPY service-registry/target/service-registry-*.jar app.jar

# Expose the port
EXPOSE 8761

# Run the JAR
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
