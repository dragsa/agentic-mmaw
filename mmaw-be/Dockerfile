FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY . .

RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew --no-daemon buildFatJar

FROM eclipse-temurin:21-jre AS runtime

WORKDIR /app

RUN groupadd --system app \
    && useradd --system --gid app app

COPY --from=build /app/app/build/libs/*-all.jar app.jar

USER app

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]