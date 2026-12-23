# syntax=docker/dockerfile:1
# Pagina y servidor en una sola imagen, para Render. Con Docker Compose se usan los de frontend/ y backend/.
FROM node:24-alpine AS pagina
WORKDIR /app
RUN corepack enable
ENV CI=true
COPY frontend/package.json frontend/pnpm-lock.yaml frontend/pnpm-workspace.yaml ./
RUN pnpm install --frozen-lockfile
COPY frontend/ .
RUN pnpm exec ng build --configuration production

FROM maven:3.9-eclipse-temurin-25-alpine AS servidor
WORKDIR /app
COPY backend/ .
COPY --from=pagina /app/dist/viajes-marta-cotera/browser bootstrap/src/main/resources/static
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:25-jre-alpine
RUN apk upgrade --no-cache && addgroup -S app && adduser -S app -G app
USER app
WORKDIR /app
COPY --from=servidor /app/bootstrap/target/bootstrap-0.1.0-SNAPSHOT.jar app.jar
# Render da 512 MB y muy poca CPU: menos memoria reservada y un arranque mas corto.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=50 -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xss512k"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
