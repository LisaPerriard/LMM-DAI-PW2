# First stage: maven build
FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml .

RUN mvn dependency:go-offline

COPY src/ src/

RUN mvn package

#Second stage: runtime image
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/target/LMM-DAI-PW2-1.0-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]

LABEL org.opencontainers.image.source=https://github.com/LisaPerriard/LMM-DAI-PW2