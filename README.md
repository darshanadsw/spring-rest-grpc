# Spring REST + gRPC (Spec-First)

A Spring Boot 3 application that follows a **spec-first** approach for both **REST (OpenAPI)** and **gRPC (Protocol Buffers)**.

## Features

- **OpenAPI 3** spec in `specs/openapi/` — single source of truth for REST API
- **Protocol Buffers** in `specs/proto/` — single source of truth for gRPC
- **Validation** — OpenAPI and proto specs are validated in CI
- **Versioned specs** — `api-v1.yaml`, `api-v2.yaml` (breaking demo), and `api/v1/`, `api/v2/` for proto; breaking-change checks in CI
- **Generated code** — server interfaces + models (REST) and Java/gRPC stubs (proto) generated at build time
- **Generated REST client** — Java client generated from the same OpenAPI spec
- **CI/CD** — GitHub Actions: validate specs, run breaking checks, then build and test

## Project layout

```
specs/
  openapi/
    api-v1.yaml          # REST API spec (v1)
    api-v2.yaml          # REST API spec (v2, breaking: itemId/summary)
  proto/
    buf.yaml             # Buf lint & breaking config
    buf.gen.yaml         # Buf codegen (for buf CLI)
    api/v1/
      example.proto      # gRPC service spec (v1)
    api/v2/
      example.proto      # gRPC service spec (v2, breaking: item_id/summary)
src/main/java/...        # App code + implementations of generated APIs
target/generated-sources/ # OpenAPI & proto generated code (do not edit)
```

## Build

```bash
mvn clean verify
```

This will:

1. Validate and generate from `specs/openapi/api-v1.yaml` (server API + models, and REST client).
2. Compile `specs/proto/**/*.proto` to Java and gRPC stubs.
3. Compile the application and run tests.

## Run

```bash
mvn spring-boot:run
```

- **REST v1**: http://localhost:8080/api/v1/items (schema: `id`, `description`)
- **REST v2**: http://localhost:8080/api/v2/items (breaking: `itemId`, `summary`)
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **gRPC**: localhost:9090 — both `api.v1.ExampleService` and `api.v2.ExampleService` are registered

## Spec-first workflow

1. **Edit specs** — Change `specs/openapi/api-v1.yaml` or `specs/proto/api/v1/*.proto`.
2. **Validate** (optional, before pushing):
   - OpenAPI: `npx @apidevtools/swagger-cli validate specs/openapi/api-v1.yaml`
   - Proto: `buf lint specs/proto` (requires [Buf](https://buf.build))
3. **Regenerate** — `mvn generate-sources` (or full `mvn clean compile`).
4. **Implement** — Update REST controller and gRPC service to match new operations/schemas.
5. **CI** — On push/PR, GitHub Actions runs validation, breaking checks, and `mvn verify`.

## Breaking changes

- **OpenAPI**: CI uses `oasdiff` to compare the current spec to `main`. Breaking changes fail the build (turn off `continue-on-error` in `.github/workflows/ci.yml` once `main` has the spec).
- **Proto**: CI runs `buf breaking` against `main`. Breaking changes fail the build (turn off `continue-on-error` when appropriate).

## Adding a new API version

- **REST**: Add `specs/openapi/api-v2.yaml`, add an OpenAPI Generator execution in `pom.xml` for it, and implement the new API (e.g. under `/api/v2`).
- **gRPC**: Add `specs/proto/api/v2/` and new `.proto` files; generate and implement the new service.

## Tech stack

- Spring Boot 3.4, Java 21
- OpenAPI Generator (server + client), Springdoc (Swagger UI)
- Protocol Buffers + gRPC (xolstice protobuf-maven-plugin), net.devh grpc-spring-boot-starter
- Buf (lint & breaking), oasdiff (OpenAPI diff)
