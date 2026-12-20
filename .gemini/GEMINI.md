# BookStore App (`bookstore-app`) — Repository Context

## Overview

`bookstore-app` (`com.bookstore:bookstore-app`, `0.0.1-SNAPSHOT`) is a multi-module Maven microservices project built with **Java 21** (Amazon Corretto) and **Spring Boot 4.2.0**.

Currently implemented modules:
- **`catalog-service`** (`com.bookstore:catalog-service`) — Book catalog microservice exposing REST APIs, backed by PostgreSQL, Spring Data JPA, and Flyway migrations.

---

## Repository Structure

```text
bookstore-app/
├── .gemini/
│   ├── GEMINI.md                          # Repository context & conventions for prompting
│   └── skills/
│       └── code-review-push/SKILL.md      # Code review, file segregation, and local-only commit workflow
├── pom.xml                                # Multi-module parent POM (Java 21, Spring Boot 4.2.0, Spotless, git-commit-id)
├── mvnw / mvnw.cmd                        # Maven Wrapper 3.3.4 (Maven 3.9.6)
├── deployment/
│   └── docker-compose/
│       └── infra.yml                      # Local infrastructure (PostgreSQL 16 as catalog-db)
├── .github/workflows/
│   └── catalog-service.yml                # GitHub Actions CI for catalog-service
└── catalog-service/
    ├── pom.xml                            # Service POM (Spring WebMVC, Data JPA, Flyway, Actuator, OpenAPI, Testcontainers, REST Assured)
    └── src/
        ├── main/
        │   ├── java/com/bookstore/catalog/
        │   │   ├── CatalogServiceApplication.java
        │   │   ├── config/
        │   │   │   └── ApplicationProperties.java  # @ConfigurationProperties(prefix = "catalog")
        │   │   ├── domain/
        │   │   │   ├── model/
        │   │   │   │   ├── dto/           # Product, PagedResult<T> records
        │   │   │   │   └── entity/        # ProductEntity (maps to products table)
        │   │   │   ├── repository/        # ProductRepository (JpaRepository)
        │   │   │   └── service/           # ProductService (read-only transactional queries)
        │   │   └── web/
        │   │       └── controllers/       # ProductController (/api/products)
        │   └── resources/
        │       ├── application.yml        # Port 8081, DB env vars, JPA validate, Actuator config
        │       └── db/migration/
        │           ├── V1__create_products_table.sql
        │           └── V2__add_books_data.sql
        └── test/
            ├── java/com/bookstore/catalog/
            │   ├── AbstractIT.java
            │   ├── CatalogServiceApplicationTests.java
            │   ├── TestCatalogServiceApplication.java
            │   ├── TestcontainersConfiguration.java
            │   ├── domain/service/
            │   │   └── ProductServiceTests.java
            │   └── web/controllers/
            │       └── ProductControllerTests.java
            └── resources/
                └── test-data.sql          # Deterministic 15-book seed for @Sql tests
```

---

## Tech Stack & Dependencies (`catalog-service`)

- **Runtime & Web**: `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, `springdoc-openapi-starter-webmvc-ui` (`3.2.1`)
- **Persistence**: `spring-boot-starter-data-jpa`, `spring-boot-starter-flyway`, `flyway-database-postgresql`, `org.postgresql:postgresql`
- **Observability**: `spring-boot-starter-actuator`, `micrometer-registry-prometheus`, `git-commit-id-maven-plugin` (`10.0.1`)
- **Tooling**: `lombok` (optional, configured in `maven-compiler-plugin` annotation processors alongside `spring-boot-configuration-processor`), `spring-boot-devtools`
- **Testing**:
  - Spring Boot 4 modular test starters: `spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`, `spring-boot-starter-flyway-test`, `spring-boot-starter-validation-test`, `spring-boot-starter-actuator-test`
  - Integration testing: `spring-boot-testcontainers`, `testcontainers-junit-jupiter`, `testcontainers-postgresql`, `io.rest-assured:rest-assured` (`7.0.0`), `io.rest-assured:json-path-gpath` (`7.0.0`)

---

## Configuration, Database & Conventions

### Application Config (`catalog-service/src/main/resources/application.yml`)
- `server.port`: `8081`
- `spring.application.name`: `catalog-service`
- **Datasource** (overridable via env vars):
  - `DB_URL` → default `jdbc:postgresql://localhost:15432/postgres`
  - `DB_USERNAME` → default `postgres`
  - `DB_PASSWORD` → default `postgres`
- **JPA**:
  - `spring.jpa.open-in-view: false`
  - `spring.jpa.hibernate.ddl-auto: validate` — Hibernate only validates schema; **all schema changes must be added as Flyway migrations** under `catalog-service/src/main/resources/db/migration/`.
- **Actuator**: Exposes `health`, `info`, `metrics`, `prometheus` with `management.info.git.mode: full`.
- **Catalog Properties** (`ApplicationProperties` via `@ConfigurationPropertiesScan` on `CatalogServiceApplication`):
  - `catalog.page-size` (`CATALOG_PAGE_SIZE`, default `10`, validated `@Min(1)`).

### Database Schema & Seed Data
- **Local Docker Compose** (`deployment/docker-compose/infra.yml`, project `bookstore-infra`):
  - `catalog-db` (`postgres:16`), port `15432:5432`, user/password/db `postgres`, 512M memory limit, persistent volume `catalog_db_data`.
- **Flyway Migrations**:
  - `V1__create_products_table.sql`:
    - Sequence `product_id_seq` (`start with 1 increment by 50`, matching JPA/Hibernate pooled sequence allocation).
    - Table `products`: `id` (`bigint` PK, default `nextval('product_id_seq')`), `code` (`text` NOT NULL UNIQUE), `name` (`text` NOT NULL), `description` (`text`), `image_url` (`text`), `price` (`numeric` NOT NULL).
  - `V2__add_books_data.sql`: Seeds 15 books (`P100`–`P114`).

### Timezone Requirement (`Asia/Kolkata`)
- PostgreSQL JDBC sends the JVM's default timezone on connection (`SET TimeZone = ...`), which on Windows defaults to `Asia/Calcutta` rather than `Asia/Kolkata`.
- `CatalogServiceApplication.main`, `TestCatalogServiceApplication.main`, and `AbstractIT` (via a `static` block) explicitly set:
  ```java
  TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
  ```
- Keep this initialization in any new application entry points or integration test base classes.

### Code Formatting (Spotless)
- Enforced by `spotless-maven-plugin` (`3.12.0`) during the Maven `verify` phase (`spotless:check`):
  - `palantirJavaFormat` (`2.103.0`, `formatJavadoc: true`)
  - `removeUnusedImports`
  - `importOrder`
  - `trimTrailingWhitespace`
  - `endWithNewline`
- Always run formatting or full verification after Java changes.

### Testing Conventions
- `TestcontainersConfiguration` defines a `@ServiceConnection` `PostgreSQLContainer` using `postgres:16`.
- `AbstractIT` is the base class for integration tests (`@SpringBootTest(RANDOM_PORT)`, `@Import(TestcontainersConfiguration.class)`, `Asia/Kolkata` timezone initialization, and `RestAssured.port = port` setup). `CatalogServiceApplicationTests` and `ProductControllerTests` (`@Sql("/test-data.sql")`) extend `AbstractIT`; **Docker must be running** to execute them.
- `ProductServiceTests` uses Mockito unit tests without Docker.
- `TestCatalogServiceApplication` allows launching the app locally with Testcontainers without manually starting Docker Compose.

---

## Common Commands

Use `.\mvnw.cmd` on Windows PowerShell or `./mvnw` on Linux/macOS/CI.

- **Start local PostgreSQL**:
  ```powershell
  docker compose -f deployment/docker-compose/infra.yml up -d
  ```
- **Stop local PostgreSQL**:
  ```powershell
  docker compose -f deployment/docker-compose/infra.yml down
  ```
- **Build, test, package, and check formatting (matches CI)**:
  ```powershell
  .\mvnw.cmd -B verify -pl catalog-service -am
  ```
- **Apply Spotless formatting**:
  ```powershell
  .\mvnw.cmd spotless:apply -pl catalog-service
  ```
- **Run `catalog-service` locally (requires `catalog-db` running)**:
  ```powershell
  .\mvnw.cmd -pl catalog-service spring-boot:run
  ```
- **Run `catalog-service` locally with Testcontainers**:
  ```powershell
  .\mvnw.cmd -pl catalog-service spring-boot:test-run
  ```

---

## CI/CD

- Workflow: `.github/workflows/catalog-service.yml` (`Catalog Service CI`)
- Triggers on `push` and `pull_request` to `main`, `develop*`, and `feature/**` when `catalog-service/**`, `pom.xml`, or the workflow file changes.
- Runs on `ubuntu-latest` with JDK 21 (`corretto`), Maven cache, and executes `./mvnw -B verify -pl catalog-service -am`.

---

## Notes & Context Maintenance

- **Base package & layering**: All `catalog-service` main and test sources reside under `com.bookstore.catalog`, organized into `config`, `domain.model.{dto,entity}`, `domain.repository`, `domain.service`, and `web.controllers`.
- **API & Pagination**: `GET /api/products?page=1` (`ProductController.getProducts`) uses 1-based page numbers (default `1`, page size configured by `catalog.page-size` / `10`, sorted ascending by `name`) and returns `PagedResult<Product>`.
- **Local-only / untracked files**: `.gitignore` ignores `**/target/`, `*.log`, `.idea/`, `.vscode/`, `.env*`, and `application-local.*`.
- **Keep `.gemini/GEMINI.md` up to date**: Whenever important changes happen that impact repository context (e.g., new services/modules, package moves, new endpoints/layers, schema/Flyway changes, dependency/config updates, or build/test convention changes), update `.gemini/GEMINI.md` alongside those changes.
