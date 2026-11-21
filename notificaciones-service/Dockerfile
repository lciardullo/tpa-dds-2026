FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app
COPY . .
RUN --mount=type=cache,id=donatrack-maven,target=/root/.m2,sharing=locked mvn -B --no-transfer-progress clean package spring-boot:repackage -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre
WORKDIR /app

ARG SERVICE_NAME=notificaciones-service

COPY --from=builder /app/${SERVICE_NAME}/target/${SERVICE_NAME}-0.0.1-SNAPSHOT.jar app.jar

COPY --from=builder /app/${SERVICE_NAME}/target/otel/opentelemetry-javaagent.jar /otel/opentelemetry-javaagent.jar
COPY infra/observabilidad/otel-javaagent.properties /otel/otel-javaagent.properties

EXPOSE 8080

ENTRYPOINT ["java", "-javaagent:/otel/opentelemetry-javaagent.jar", "-Dotel.javaagent.configuration-file=/otel/otel-javaagent.properties", "-jar", "app.jar"]
