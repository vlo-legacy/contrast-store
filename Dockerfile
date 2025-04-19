FROM maven:3.9-eclipse-temurin-17-alpine as build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn clean install -DskipTests

FROM eclipse-temurin:17.0.14_7-jre-alpine as runner
ARG SERVICE_NAME=contrast-store
ENV SERVICE_NAME=${SERVICE_NAME}

WORKDIR /app
COPY --from=build /app/target/*.jar ${SERVICE_NAME}.jar
ENTRYPOINT java -jar ${SERVICE_NAME}.jar