FROM gradle:8.7-jdk21 AS BUILD

WORKDIR /usr/src/mechanicshop

COPY . .

RUN gradle --no-daemon clean bootJar

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=BUILD /usr/src/mechanicshop/build/libs/app.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]