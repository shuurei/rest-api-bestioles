FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml ./

RUN mvn -B -ntp dependency:go-offline

COPY checkstyle.xml spotbugs-exclude.xml ./
COPY src ./src

RUN mvn -B -ntp clean package -DskipTests -Djava.version=21

FROM eclipse-temurin:25-jre-noble

WORKDIR /app

COPY --from=build --chown=1000:1000 /app/target/bestioles-*.jar /app/app.jar

ENV SPRING_DOCKER_COMPOSE_ENABLED=false
USER 1000:1000
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
