FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/statement-service-1.0.0.jar app.jar
USER 10001:10001
EXPOSE 8091
ENTRYPOINT ["java", "-jar", "app.jar"]
