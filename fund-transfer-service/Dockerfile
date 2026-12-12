FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/fund-transfer-service-1.0.0.jar app.jar
USER 10001:10001
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]
