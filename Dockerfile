FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app

# Gradle 파일들 복사
COPY gradle gradle
COPY gradlew .
COPY build.gradle .
COPY settings.gradle .

# 소스 코드 복사
COPY src src

# Gradle 빌드 실행
RUN ./gradlew clean build -x test

# 실행 단계
FROM eclipse-temurin:17-jre-alpine

COPY --from=builder /app/build/libs/*-SNAPSHOT.war /dku_capstone_1st_backend.war

ENTRYPOINT ["java","-jar","/dku_capstone_1st_backend.war"]