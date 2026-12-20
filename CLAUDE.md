# CLAUDE.md

@.gemini/GEMINI.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Development Commands

**Build and verify** (matches CI):

```bash
.\mvnw.cmd -B verify -pl catalog-service -am
```

**Format code** (enforced via Spotless):

```bash
.\mvnw.cmd spotless:apply -pl catalog-service
```

**Run catalog-service locally** (requires PostgreSQL running):

```bash
  docker compose -f deployment/docker-compose/infra.yml up -d
  .\mvnw.cmd -pl catalog-service spring-boot:run
```

**Run tests**:

- Integration tests (require Docker): `.\mvnw.cmd test`
- Unit tests only (Mockito, no Docker): `.\mvnw.cmd test -Dtest=ProductServiceTests`

**Database** (local Docker Compose):

- PostgreSQL 16 on port 15432
- User/password/db: `postgres/postgres/postgres`
- Project: `bookstore-infra`
- Persistent volume: `catalog_db_data`

## Architecture Overview

**Multi-module Maven project** with Spring Boot 4.2.0 + Java 21 in the catalog-service module.

**Layered structure** under `com.bookstore.catalog`:

- `config` — `ApplicationProperties` (`@ConfigurationProperties` for `catalog.*`)
- `domain.model.dto` — Data transfer objects (`Product`, `PagedResult<T>`)
- `domain.model.entity` — JPA entities (`ProductEntity`)
- `domain.repository` — `ProductRepository` (Spring Data JPA)
- `domain.service` — `ProductService` — read-only transactional queries, business logic
- `web.controllers` — `ProductController` — `/api/products` (1-based pagination, sorted by name)

**Data flow**: `ProductEntity` (JPA, PostgreSQL) ↔ `ProductRepository` (Spring Data) → `ProductService` (service layer) → `Product` DTO → `ProductController` → HTTP

**hibernate.ddl-auto = validate** — schema changes must be added as Flyway migrations in `catalog-service/src/main/resources/db/migration/`.

## Important Patterns & Conventions

**Asia/Kolkata timezone**: On Windows, JDBC sends JVM default timezone (`Asia/Calcutta`) during PostgreSQL connection, which differs from expected `Asia/Kolkata`. All application entry points (`CatalogServiceApplication.main`, `TestCatalogServiceApplication.main`, `AbstractIT`) must call `TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"))` in a static block.

**Pagination**: 1-based page numbers (`page=1`), page size from `catalog.page-size` config (env var `CATALOG_PAGE_SIZE`, default `10`), sorted ascending by name.

**Code formatting**: Spotless enforces `palantirJavaFormat` + `removeUnusedImports` + `importOrder` through `spotless:check` on the `verify` phase. Always run after Java changes.

**Test organization**:

- `AbstractIT` — base class for integration tests (`@SpringBootTest(RANDOM_PORT)`, `TestcontainersConfiguration`, Asia/Kolkata timezone, `RestAssured.port=port`)
- `CatalogServiceApplicationTests`, `ProductControllerTests` extend `AbstractIT` (require Docker)
- `ProductServiceTests` uses Mockito only (no testcontainers)

**API endpoint**: `GET /api/products?page={pageNo}` returns `PagedResult<Product>`.

## Configuration

**Environment variables** (override defaults):

- `DB_URL` → default `jdbc:postgresql://localhost:15432/postgres`
- `DB_USERNAME` → default `postgres`
- `DB_PASSWORD` → default `postgres`
- `CATALOG_PAGE_SIZE` → default `10`

**Actuator sinks** exposed: `health`, `info`, `metrics`, `prometheus` (management.info.git.mode: full).

**Code review workflow**: When pushing to feature branches, use the `code-review-push` skill from `.gemini/skills/code-review-push/` to run local code review before pushing.
