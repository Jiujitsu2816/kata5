FROM eclipse-temurin:21-jre-alpine
COPY catalog-service/target/catalog-service.jar /app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]