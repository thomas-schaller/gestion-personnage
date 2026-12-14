FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY personnage-domain ./personnage-domain
COPY personnage-application ./personnage-application
COPY personnage-rest ./personnage-rest
COPY personnage-persistence ./personnage-persistence
COPY personnage-bootstrap ./personnage-bootstrap
RUN mvn -B -ntp clean verify

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system app \
    && useradd --system --gid app app
COPY --from=build --chown=app:app /workspace/personnage-bootstrap/target/personnage-bootstrap-0.0.1-SNAPSHOT.jar app.jar
USER app
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=5s --start-period=60s --retries=6 CMD curl --fail --silent --show-error --max-time 3 "http://127.0.0.1:${PORT:-8080}/actuator/health" || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
