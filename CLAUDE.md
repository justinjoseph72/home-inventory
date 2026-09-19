# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

A Spring Boot 4 / Java 25 home inventory service backed by MongoDB. The project is early-stage: a single `InventoryController` (`/v1/inventory`) exposes category and item creation/lookup, layered as controller → handler → service → repository.

## Commands

Local MongoDB (required for running/testing anything that touches the repository layer) is started via Docker Compose:

```bash
docker-compose up -d       # starts mongodb (27017) and mongo-express admin UI (8081)
```

Build, test, run:

```bash
./gradlew build             # compile + test + assemble
./gradlew test              # run the JUnit 5 test suite
./gradlew test --tests "com.justin.app.home_inventory.HomeInventoryApplicationTests"  # single test class
./gradlew bootRun           # run the app locally (connects to mongodb on localhost:27017)
```

GraalVM native image (requires GraalVM; `.sdkmanrc` pins `java=25.2.4-graalce`):

```bash
./gradlew bootBuildImage    # build a lightweight OCI container via Cloud Native Buildpacks
./gradlew nativeCompile     # produce a native executable at build/native/nativeCompile/home-inventory
./gradlew nativeTest        # run the test suite inside a native image
```

Docker image (multi-stage: JDK build stage on `amazoncorretto:25-al2023-jdk`, runtime stage on `eclipse-temurin:25-jre-alpine`):

```bash
# build; COMMIT_HASH becomes the `commit-hash` image label (defaults to "unknown")
docker build --build-arg COMMIT_HASH=$(git rev-parse --short HEAD) -t home-inventory:latest .

# run without MongoDB (default: spring.mongodb.enabled=false, no-op service implementations)
docker run --rm -p 8080:8080 home-inventory:latest

# run against the docker-compose MongoDB published on the host's 27017
docker run --rm -p 8080:8080 \
  --add-host=host.docker.internal:host-gateway \
  -e MONGA_ENABLE=true \
  -e SPRING_MONGODB_HOST=host.docker.internal \
  home-inventory:latest

# extra JVM flags go after the image name and arrive as $1 of run.sh (quote multiple flags)
docker run --rm -p 8080:8080 home-inventory:latest "-Xss512k -Dfoo=bar"

# read the commit label back
docker inspect --format '{{ index .Config.Labels "commit-hash" }}' home-inventory:latest
```

Docker gotchas:

- `application.yaml` hardcodes `spring.mongodb.host: localhost`, which is the container itself. Override it with `SPRING_MONGODB_HOST` (Spring relaxed binding); `SPRING_MONGODB_USERNAME`/`SPRING_MONGODB_PASSWORD` work the same way.
- The Mongo toggle env var is spelled `MONGA_ENABLE` (sic) in `application.yaml`. With it `false`/unset, the `*NoMongoImpl` services are used and return empty/null results.
- The `Dockerfile` copies `build/libs/home-inventory-0.0.1-SNAPSHOT.jar`; update that path when `version` in `build.gradle` changes. (Spring Boot also emits a `-plain.jar`, so it is not wildcarded.)
- The build stage installs `findutils` because the Gradle wrapper needs `xargs`, which the AL2023 image lacks.
- The image entrypoint is `run.sh` (copied with `--chmod=755`); it applies `-XX:MaxRAMPercentage=25.0` plus any flags passed as `$1`.
- `.dockerignore` excludes `.git`, `build`, `db_queries`, `request_collection` and all `*.md` files from the build context.
- This machine has Compose v2, so the command is `docker compose`; the hyphenated `docker-compose` is not installed.

## Architecture

- **Package root**: `com.justin.app.home_inventory`. Note the underscore — the Gradle group `com.justin.app` combined with artifact `home-inventory` produces an invalid Java package segment, so `home_inventory` is used instead (see `HELP.md`).
- **Domain layout**: entities and Spring Data repositories live together under `data.model.<domain>` (e.g. `data.model.inventory` holds `CostcoList` and `CostcoListRepository`). Follow this convention for new domains rather than separating entities/repositories into different top-level packages.
- **Persistence**: Spring Data MongoDB. Repositories extend `MongoRepository<T, String>`; entities use `@Document`, Lombok `@Builder`/`@Getter`/`@NoArgsConstructor`/`@AllArgsConstructor` for boilerplate, and `@Id` for the Mongo `_id`. `@EnableMongoRepositories` is declared on `HomeInventoryApplication`.
- **Configuration**: `src/main/resources/application.yaml` holds the Mongo URI/credentials/database (`inventory_list`), which must match the credentials in `docker-compose.yaml`.
- **API layer**: `api.InventoryController` (`/v1/inventory`) → `api.handler.InventoryHandler` → `service.*` → `data.model.inventory` repositories. Endpoints: `POST /item`, `POST /categories`, `GET /categories`, `GET /categories/{id}`. `springdoc-openapi-starter-webmvc-ui` serves Swagger UI at `/swagger-ui.html` and the spec at `/v3/api-docs`. Actuator uses base path `/` and exposes `/health`, `/info` and `/threaddump`.
- **Mongo toggle**: services come in pairs selected by `@ConditionalOnProperty(name = "spring.mongodb.enabled")` — `*Impl` when `true`, `*NoMongoImpl` when `false`. Add both variants when introducing a new service. The flag is driven by the `MONGA_ENABLE` env var (default `false`).
- **Logging**: `logback-spring.xml` uses a custom `InventoryLogEncoder` (logstash JSON). `GitInfoLoggingInitializer` puts the short git commit from `git.properties` (generated by the `gradle-git-properties` plugin) into each log line as `commit`, so it is `null` for log lines emitted before that bean initializes.
- **Tests**: integration tests use Testcontainers (`ContainerConfig` starts `mongo:8.3`), so Docker must be running for `./gradlew test`.
- **Reference material**: `db_queries/db_querry.md` holds sample Mongo queries and `request_collection/` holds an API request collection; neither is part of the build.
- **Native image**: the `org.graalvm.buildtools.native` Gradle plugin is configured; keep reflection-unfriendly patterns (e.g. dynamic proxies, unregistered reflection) in mind if adding new dependencies, since `nativeCompile`/`nativeTest` must keep working.