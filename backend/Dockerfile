# syntax=docker/dockerfile:1
FROM maven:3.9-eclipse-temurin-25-alpine AS build
WORKDIR /app
COPY . .
# Las pruebas se corren antes, en el equipo o en el pipeline.
RUN --mount=type=cache,target=/root/.m2 mvn -B -q package -DskipTests

FROM eclipse-temurin:25-jre-alpine AS runtime
RUN apk upgrade --no-cache && addgroup -S app && adduser -S app -G app
USER app
WORKDIR /app
COPY --from=build /app/bootstrap/target/bootstrap-0.1.0-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
