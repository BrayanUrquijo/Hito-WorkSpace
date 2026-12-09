FROM maven:3.9-eclipse-temurin-21-alpine AS construir

WORKDIR /app

COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline

COPY src ./src
RUN mvn -B -ntp -DskipTests package dependency:copy-dependencies \
    -DincludeScope=runtime \
    -DoutputDirectory=target/dependency

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -S aplicacion && adduser -S aplicacion -G aplicacion

COPY --from=construir --chown=aplicacion:aplicacion /app/target/classes /app/classes
COPY --from=construir --chown=aplicacion:aplicacion /app/target/dependency /app/dependency

RUN mkdir -p /app/data && chown aplicacion:aplicacion /app/data

USER aplicacion

ENV PORT=7070 \
    DB_URL="jdbc:h2:file:/app/data/hito-workspace;DB_CLOSE_ON_EXIT=FALSE" \
    COOKIE_SECURE=false

EXPOSE 7070
VOLUME ["/app/data"]

ENTRYPOINT ["java", "-cp", "/app/classes:/app/dependency/*", "HitoWorkSpace"]
