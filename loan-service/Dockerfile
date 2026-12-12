FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/loan-service-1.0.0.jar app.jar
USER 10001:10001
EXPOSE 8087
ENTRYPOINT ["java", "-jar", "app.jar"]
