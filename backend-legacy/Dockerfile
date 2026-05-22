# Built from the repository root as build context (it needs the parent POM and the contract module).
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY . .
RUN mvn -ntp -B -pl backend-legacy -am -DskipTests clean package

# Run the WAR on Tomcat 9 — the last Servlet 4 / javax line, matching the legacy stack.
FROM tomcat:9.0-jre17-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /workspace/backend-legacy/target/catalog-legacy.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
