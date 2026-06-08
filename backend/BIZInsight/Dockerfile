# syntax=docker/dockerfile:1

# 1) 빌드 스테이지
FROM gradle:8.5-jdk17 AS builder
WORKDIR /app
# Gradle 프로젝트가 있는 폴더만 복사
COPY . .
# gradle wrapper가 없다면 gradle 명령으로도 충분
RUN gradle clean bootJar --no-daemon

# 2) 런타임 스테이지 (슬림 JRE)
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]