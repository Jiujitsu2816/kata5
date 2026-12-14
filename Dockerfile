FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY . .
RUN mvn -q -pl catalog-service -am package -DskipTests

FROM eclipse-temurin:21-jre-alpine
COPY --from=build /src/catalog-service/target/catalog-service.jar /app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]