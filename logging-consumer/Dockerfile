# Use a minimal, secure Java 21 Runtime Environment as the base image.
# The '-alpine' tag ensures the image is very small.
FROM eclipse-temurin:21-jre-alpine

# Set the working directory inside the container to /app
WORKDIR /app

# Argument to specify the path to the JAR file created by Maven.
# The wildcard (*) handles variations in version numbers in the filename.
ARG JAR_FILE=target/logging-consumer-*.jar

# Copy the JAR file from your local machine's 'target' directory into the container.
# Rename it to 'app.jar' for a consistent and simple run command.
COPY ${JAR_FILE} app.jar

# Expose the port that the logging-consumer service runs on (as defined in its application.yml).
EXPOSE 9090

# The command that will be executed when the container starts.
# This runs the Spring Boot application.
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
