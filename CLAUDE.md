# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

A Spring Boot 4 / Java 25 home inventory service backed by MongoDB. The project is very early-stage: currently a single domain model (`CostcoList`) with a repository and no REST controllers yet.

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

## Architecture

- **Package root**: `com.justin.app.home_inventory`. Note the underscore — the Gradle group `com.justin.app` combined with artifact `home-inventory` produces an invalid Java package segment, so `home_inventory` is used instead (see `HELP.md`).
- **Domain layout**: entities and Spring Data repositories live together under `data.model.<domain>` (e.g. `data.model.inventory` holds `CostcoList` and `CostcoListRepository`). Follow this convention for new domains rather than separating entities/repositories into different top-level packages.
- **Persistence**: Spring Data MongoDB. Repositories extend `MongoRepository<T, String>`; entities use `@Document`, Lombok `@Builder`/`@Getter`/`@NoArgsConstructor`/`@AllArgsConstructor` for boilerplate, and `@Id` for the Mongo `_id`. `@EnableMongoRepositories` is declared on `HomeInventoryApplication`.
- **Configuration**: `src/main/resources/application.yaml` holds the Mongo URI/credentials/database (`inventory_list`), which must match the credentials in `docker-compose.yaml`.
- **API layer**: `springdoc-openapi-starter-webmvc-ui` is on the classpath for OpenAPI/Swagger UI once REST controllers are added, but none exist yet.
- **Native image**: the `org.graalvm.buildtools.native` Gradle plugin is configured; keep reflection-unfriendly patterns (e.g. dynamic proxies, unregistered reflection) in mind if adding new dependencies, since `nativeCompile`/`nativeTest` must keep working.