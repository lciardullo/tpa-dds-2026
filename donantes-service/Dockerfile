FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY . .
RUN ./mvnw clean package -pl donantes-service -am -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/donantes-service/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
