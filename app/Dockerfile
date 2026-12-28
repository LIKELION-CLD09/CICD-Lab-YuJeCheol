# Stage 1: JDK 21 환경에서 Gradle JAR 빌드
FROM eclipse-temurin:21-jdk AS builder

WORKDIR /app

COPY gradlew gradlew
COPY gradle gradle
COPY build.gradle settings.gradle ./

RUN sed -i 's/\r$//' gradlew \
    && chmod +x gradlew

COPY src src

RUN ./gradlew clean bootJar -x test --no-daemon \
    && find build/libs -maxdepth 1 -type f -name '*.jar' ! -name '*-plain.jar' -exec cp {} build/app.jar \;

# Stage 2: 경량 JRE 21 실행 환경
FROM eclipse-temurin:21-jre

WORKDIR /app

ENV TZ=Asia/Seoul

COPY --from=builder /app/build/app.jar app.jar

ARG APP_VERSION=v1
ENV APP_VERSION=${APP_VERSION}
ENV APP_COLOR=blue

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]