FROM maven:3.9.11-eclipse-temurin-25 AS build
WORKDIR /workspace
COPY pom.xml mvnw ./
COPY .mvn .mvn
RUN ./mvnw -B dependency:go-offline
COPY src src
RUN ./mvnw -B package

FROM eclipse-temurin:25-jre AS runtime
WORKDIR /app
RUN useradd --system --no-create-home spring
COPY --from=build --chown=spring:spring /workspace/target/gestionale-*.jar app.jar
USER spring
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
