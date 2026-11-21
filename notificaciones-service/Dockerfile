FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

ARG SERVICE_NAME=notificaciones-service

COPY . .

RUN mvn clean package spring-boot:repackage -pl ${SERVICE_NAME} -am -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre
WORKDIR /app

ARG SERVICE_NAME=notificaciones-service

COPY --from=builder /app/${SERVICE_NAME}/target/${SERVICE_NAME}-0.0.1-SNAPSHOT.jar app.jar

COPY --from=builder /app/${SERVICE_NAME}/target/otel/opentelemetry-javaagent.jar /otel/opentelemetry-javaagent.jar
COPY infra/observabilidad/otel-javaagent.properties /otel/otel-javaagent.properties

EXPOSE 8080

ENTRYPOINT ["java", "-javaagent:/otel/opentelemetry-javaagent.jar", "-Dotel.javaagent.configuration-file=/otel/otel-javaagent.properties", "-jar", "app.jar"]
