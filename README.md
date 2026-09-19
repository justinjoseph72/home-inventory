# Home Inventory

A Spring Boot 4 / Java 25 service for keeping track of what is in the house — item categories, items and where they are stored — backed by MongoDB.

## Requirements

- Java 25 (a Gradle toolchain is configured; `.sdkmanrc` pins a GraalVM CE build)
- Docker (for local MongoDB, the container image, and the Testcontainers-based tests)

## Quick start

Start MongoDB and the mongo-express admin UI:

```bash
docker compose up -d      # mongodb on 27017, mongo-express on http://localhost:8081
```

Run the app. MongoDB support is off by default, so enable it with `MONGA_ENABLE`:

```bash
MONGA_ENABLE=true ./gradlew bootRun
```

The service listens on <http://localhost:8080>.

## Configuration

Settings live in `src/main/resources/application.yaml` and can be overridden with environment variables (Spring relaxed binding).

| Setting | Env var | Default |
| --- | --- | --- |
| Enable Mongo-backed services | `MONGA_ENABLE` | `false` |
| Mongo host | `SPRING_MONGODB_HOST` | `localhost` |
| Mongo port | `SPRING_MONGODB_PORT` | `27017` |
| Mongo username / password | `SPRING_MONGODB_USERNAME` / `SPRING_MONGODB_PASSWORD` | `mongo_user` / `password` |
| Database | `SPRING_MONGODB_DATABASE` | `inventory_list` |

The default credentials match `docker-compose.yaml`. When `MONGA_ENABLE` is `false`, no-op service implementations are used and the API returns empty or null results.

## API

Base path: `/v1/inventory`

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/item` | Create an item |
| `POST` | `/categories` | Create a category |
| `GET` | `/categories` | List all categories |
| `GET` | `/categories/{id}` | Get a category by id |

Example:

```bash
curl -X POST localhost:8080/v1/inventory/categories \
  -H 'Content-Type: application/json' \
  -d '{"name":"snacks","description":"Snacks and treats"}'
```

Other endpoints:

- Swagger UI: <http://localhost:8080/swagger-ui.html> (OpenAPI spec at `/v3/api-docs`)
- Actuator: `/health`, `/info`, `/threaddump`

Sample requests are in `request_collection/`, and sample Mongo queries are in `db_queries/`.

## Build and test

```bash
./gradlew build           # compile + test + assemble
./gradlew test            # tests (Testcontainers starts its own MongoDB, so Docker must be running)
./gradlew bootJar         # build/libs/home-inventory-0.0.1-SNAPSHOT.jar
```

## Docker

The `Dockerfile` is a two-stage build: Gradle builds the jar on a JDK image, and only the jar and `run.sh` are copied onto a slim `eclipse-temurin:25-jre-alpine` runtime image.

Build, passing the git commit as the `commit-hash` image label:

```bash
docker build --build-arg COMMIT_HASH=$(git rev-parse --short HEAD) -t home-inventory:latest .
```

Run without MongoDB:

```bash
docker run --rm -p 8080:8080 home-inventory:latest
```

Run against the Compose MongoDB on the host. `localhost` inside a container is the container itself, so point the app at the host:

```bash
docker run --rm -p 8080:8080 \
  --add-host=host.docker.internal:host-gateway \
  -e MONGA_ENABLE=true \
  -e SPRING_MONGODB_HOST=host.docker.internal \
  home-inventory:latest
```

Extra JVM flags go after the image name (quote multiple flags). The default is `-XX:MaxRAMPercentage=25.0`:

```bash
docker run --rm -p 8080:8080 home-inventory:latest "-Xss512k"
```

Check which commit an image was built from:

```bash
docker inspect --format '{{ index .Config.Labels "commit-hash" }}' home-inventory:latest
```

Note: the `Dockerfile` copies `home-inventory-0.0.1-SNAPSHOT.jar` by name, so update it when the version in `build.gradle` changes.

## Native image

Requires GraalVM:

```bash
./gradlew nativeCompile   # build/native/nativeCompile/home-inventory
./gradlew nativeTest
./gradlew bootBuildImage  # OCI image via Cloud Native Buildpacks
```

## Project layout

Package root: `com.justin.app.home_inventory` (the underscore is deliberate; see `HELP.md`).

- `api` — REST controller, request/response models and handlers
- `service` — business logic; `*Impl` (Mongo) and `*NoMongoImpl` variants
- `data.model.inventory` — MongoDB documents and Spring Data repositories
- `domain` — internal domain models
- `infra.logging` — JSON log encoder and git-commit log enrichment


## Pushing image to ECR
An ecr repository name `home-inventory` is created. Following commands required to be run to push

```bash
aws_account_id=$(aws sts get-caller-identity --query 'Account' | sed 's/"//g')
aws ecr get-login-password --region eu-west-2 | docker login --username AWS --password-stdin $aws_account_id.dkr.ecr.eu-west-2.amazonaws.com
```

find the ecr repository using
```bash
aws ecr describe-repositories --region eu-west-2
```
Once the docker login is successful we need to find the image id with latest tag and then tag it to the ecr repository

run the following command to get the latest image id
```bash
image_id=$(docker images --filter 'label=app-name=home-inventory' --filter 'dangling=false' --format "{{.Repository}}:{{.Tag}}|{{.ID}}" | grep -v 'dkr.ecr.' | grep 'latest' | awk -F '|' '{print $2}')
```

Using the following command get the ecr repository uri
```bash
repository_uri=$(aws ecr describe-repositories --repository-names --output json home-inventory | jq -r '.repositories[0].repositoryUri')
```

following command will tag the image to the ecr repository
```bash
docker tag $image_id "${repository_uri}:latest" 
```

All this is done in script
```bash
./pushImageToEcr.sh
```