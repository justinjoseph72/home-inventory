FROM amazoncorretto:25-al2023-jdk AS build-stage
RUN dnf install -y findutils && dnf clean all
WORKDIR /usr/local/home-inventory
COPY . ./
RUN ./gradlew clean bootJar -x test

FROM eclipse-temurin:25-jre-alpine AS run-stage
ARG COMMIT_HASH=unknown
LABEL app-name=home-inventory
LABEL commit-hash=$COMMIT_HASH
RUN addgroup -g 1000 appuser && \
    adduser -D -u 1000 -G appuser appuser
WORKDIR /usr/local/home-inventory
COPY --from=build-stage --chown=appuser:appuser /usr/local/home-inventory/build/libs/home-inventory-0.0.1-SNAPSHOT.jar app.jar
COPY --from=build-stage --chown=appuser:appuser --chmod=755 /usr/local/home-inventory/run.sh run.sh
USER appuser
EXPOSE 8080
ENTRYPOINT ["./run.sh"]
