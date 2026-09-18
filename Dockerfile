FROM amazoncorretto:25-al2023-jdk AS build-stage
RUN dnf install -y findutils && dnf clean all
WORKDIR /usr/local/home-inventory
COPY . ./
RUN ./gradlew clean bootJar -x test

FROM eclipse-temurin:25-jre-alpine AS run-stage
ARG COMMIT_HASH=unknown
LABEL commit-hash=$COMMIT_HASH
WORKDIR /usr/local/home-inventory
COPY --from=build-stage /usr/local/home-inventory/build/libs/home-inventory-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
