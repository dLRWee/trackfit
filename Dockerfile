# syntax=docker/dockerfile:1

FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /workspace
COPY pom.xml ./
RUN mvn -B -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN groupadd --system trackfit \
    && useradd --system --gid trackfit --no-create-home --home-dir /app trackfit
COPY --from=build /workspace/target/trackfit-*.jar /app/trackfit.jar
USER trackfit
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/trackfit.jar"]
