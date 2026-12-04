FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY src/main/java ./src/main/java
COPY src/main/resources ./src/main/resources
RUN mkdir -p out \
    && find src/main/java -name '*.java' -print0 | xargs -0 javac -encoding UTF-8 -d out \
    && cp -R src/main/resources/. out/

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/out ./out
RUN mkdir -p /app/data
EXPOSE 8080
CMD ["java", "-cp", "out", "com.trash2cash.Main"]