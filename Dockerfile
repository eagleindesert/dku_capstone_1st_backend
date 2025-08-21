FROM openjdk:17-alpine AS builder

WORKDIR /app

# Gradle 파일들 복사
COPY gradle gradle
COPY gradlew .
COPY gradlew.bat .
COPY build.gradle .
COPY settings.gradle .

# 소스 코드 복사
COPY src src

# Gradle 빌드 실행
RUN ./gradlew clean build -x test

# 실행 단계
FROM openjdk:17-alpine

COPY --from=builder /app/build/libs/*.war /dku_capstone_1st_backend.war

ENTRYPOINT ["java","-jar","-Dspring.profiles.active=prod","/dku_capstone_1st_backend.war"]