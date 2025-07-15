FROM openjdk:17-alpine

ARG JAR_FILE=/build/libs/dku_capstone_1st-0.0.1-SNAPSHOT.war

COPY ${JAR_FILE} /dku_capstone_1st_backend.war

ENTRYPOINT ["java","-jar","-Dspring.profiles.active=prod","/dku_capstone_1st_backend.war"]