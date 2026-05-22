# Built from the repository root as build context (it needs the parent POM and the contract module).
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY . .
RUN mvn -ntp -B -pl backend-modern -am -DskipTests clean package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/backend-modern/target/catalog-modern.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
