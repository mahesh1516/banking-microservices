FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/card-management-service-1.0.0.jar app.jar
USER 10001:10001
EXPOSE 8088
ENTRYPOINT ["java", "-jar", "app.jar"]
