FROM gradle:8.14.3-jdk24 AS build

WORKDIR /home/gradle/project

COPY gradle gradle
COPY settings.gradle.kts settings.gradle.kts
COPY build.gradle.kts build.gradle.kts
COPY gradle.properties gradle.properties

COPY src src

RUN gradle --no-daemon clean installDist

FROM azul/zulu-openjdk-alpine:24 AS runtime

WORKDIR /app

COPY --from=build /home/gradle/project/build/install/drivio /app

ENV JAVA_OPTS="-XX:+UseG1GC -XX:MaxRAMPercentage=75 -XX:InitialRAMPercentage=50 -XX:+ExitOnOutOfMemoryError"

ENTRYPOINT ["/app/bin/drivio"]
