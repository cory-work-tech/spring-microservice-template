FROM eclipse-temurin:21
WORKDIR /app
COPY target/microservice-template-*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
