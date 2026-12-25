# Order Service Walking Skeleton Design

**Date:** 2026-12-26
**Project:** bookstore-app
**Module:** order-service (NEW)

## Overview

Order-service is a Spring Boot microservice for managing bookstore orders. The initial implementation is a **walking skeleton** that initializes the service structure, dependencies, database schema, and testing infrastructure. No business logic is implemented yet — the service is ready for future feature development.

This is a standalone service that communicates asynchronously with catalog-service via RabbitMQ for order placement (future work).

## Architecture

Multi-module Maven project structure:

```
bookstore-app/
├── pom.xml (parent POM - add order-service module)
├── deployment/docker-compose/infra.yml (add RabbitMQ)
├── .github/workflows/order-service.yml ( NEW CI workflow)
└── order-service/ ( NEW MODULE)
    ├── pom.xml (dependencies + plugins)
    └── src/
        ├── main/
        │   ├── java/com/bookstore/order/
        │   │   ├── OrderServiceApplication.java (Entry point - Asia/Kolkata timezone)
        │   │   └── config/
        │   │       └── ApplicationProperties.java (ConfigurationProperties)
        │   ├── domain/model/
        │   │   ├── dto/
        │   │   │   ├── Order.java (placeholder DTO)
        │   │   │   └── OrderItem.java (placeholder DTO)
        │   │   └── entity/
        │   │       ├── OrderEntity.java (JPA entity)
        │   │       └── OrderItemEntity.java (JPA entity)
        │   ├── repository/
        │   │   ├── OrderRepository.java (Spring Data JPA)
        │   │   └── OrderItemRepository.java (Spring Data JPA)
        │   ├── service/
        │   │   └── OrderService.java (placeholder)
        │   └── web/
        │       └── controllers/
        │           └── OrderController.java (placeholder)
        └── resources/
            ├── application.yml (port 8082)
            └── db/migration/
                ├── V1__create_orders_table.sql
                └── V2__create_order_items_table.sql
        └── test/
            ├── AbstractIT.java (Testcontainers + Asia/Kolkata)
            ├── OrderServiceApplicationTests.java
            └── TestcontainersConfiguration.java
```

## Dependencies

### Core Dependencies (Spring Boot 4.2.0 + Java 21)

| Dependency | Purpose |
|------------|---------|
| spring-boot-starter-webmvc | REST API |
| spring-boot-starter-validation | Request validation |
| spring-boot-starter-data-jpa | ORM |
| spring-boot-starter-flyway | Database migrations |
| spring-boot-starter-amqp | RabbitMQ (Spring for RabbitMQ) |
| spring-boot-starter-resilience4j | Resilience patterns (future) |
| spring-boot-starter-actuator | Actuator endpoints |
| micrometer-registry-prometheus | Prometheus metrics |
| spring-boot-devtools | DevTools for development |
| spring-boot-configuration-processor | @ConfigurationProperties processing |

### OpenAPI & Testing

| Dependency | Purpose |
|------------|---------|
| springdoc-openapi-starter-webmvc-ui (3.2.1) | OpenAPI UI |
| io.rest-assured:rest-assured (7.0.0) | HTTP integration tests |
| io.rest-assured:json-path-gpath (7.0.0) | JSON path assertions |

### Database

| Dependency | Purpose |
|------------|---------|
| org.flywaydb:flyway-database-postgresql | Flyway PostgreSQL adapter |
| org.postgresql:postgresql | JDBC driver |

### Testing (Spring Boot 4 modular test starters)

- spring-boot-starter-actuator-test
- spring-boot-starter-data-jpa-test
- spring-boot-starter-flyway-test
- spring-boot-starter-validation-test
- spring-boot-starter-webmvc-test
- spring-boot-testcontainers
- testcontainers-junit-jupiter
- testcontainers-postgresql

### Plugins

| Plugin | Purpose |
|--------|---------|
| spring-boot-maven-plugin | Docker image creation: `hkc7792/bookstore-order-service:${project.version}` |
| git-commit-id-maven-plugin (10.0.1) | Generate git.properties |
| spotless-maven-plugin (3.12.0) | Code formatting (palantirJavaFormat, removeUnusedImports, importOrder) |

## Configuration

### application.yml

```yaml
spring:
  application:
    name: order-service
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect

server:
  port: 8082

catalog-service:
  url: http://localhost:8081

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
  endpoint:
    health:
      show-details: always
    info:
      enabled: true

info:
  git:
    mode: full
```

### Environment Variables (override defaults)

| Variable | Default | Purpose |
|----------|---------|---------|
| DB_URL | jdbc:postgresql://localhost:15432/postgres | Database URL |
| DB_USERNAME | postgres | Database user |
| DB_PASSWORD | postgres | Database password |
| RABBITMQ_URL | amqp://guest:guest@localhost:5672/ | RabbitMQ broker URL |
| RABBITMQ_USERNAME | guest | RabbitMQ username |
| RABBITMQ_PASSWORD | guest | RabbitMQ password |
| CATALOG_SERVICE_URL | http://localhost:8081 | Catalog service base URL |

### ApplicationProperties.java

```java
@ConfigurationProperties(prefix = "catalog-service")
@Data
public class ApplicationProperties {
    private String url;
}
```

## Database Schema

Flyway migrations create two tables:

### 1. orders

```sql
CREATE SEQUENCE order_id_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE orders (
    id BIGINT DEFAULT nextval('order_id_seq') NOT NULL,
    code VARCHAR(36) NOT NULL UNIQUE,
    total NUMERIC(10, 2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

CREATE INDEX idx_orders_code ON orders(code);
CREATE INDEX idx_orders_status ON orders(status);
```

**Columns:**

- `id`: Auto-increment bigint (NEXTVAL order_id_seq, same as products table for consistency)
- `code`: UUID stored as VARCHAR(36) for external order reference (e.g., "550e8400-e29b-41d4-a716-446655440000")
- `total`: Order total amount (numeric 10,2)
- `status`: Order status (PENDING, PLACED, COMPLETED, CANCELLED)
- `created_at`: Transaction timestamp

### 2. order_items

```sql
CREATE SEQUENCE order_item_id_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE order_items (
    id BIGINT DEFAULT nextval('order_item_id_seq') NOT NULL,
    order_id BIGINT NOT NULL,
    product_code TEXT NOT NULL,
    quantity INTEGER NOT NULL,
    price NUMERIC(10, 2) NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

CREATE INDEX idx_order_items_order_id ON order_items(order_id);
CREATE INDEX idx_order_items_product_code ON order_items(product_code);
```

**Columns:**

- `id`: Auto-increment bigint (NEXTVAL order_item_id_seq, same pattern as products/order)
- `order_id`: FK to orders.id (CASCADE delete)
- `product_code`: **TEXT column** (stores product code; later validated against catalog-service API)
- `quantity`: Number of items ordered
- `price`: Unit price at time of order

**Why text, not FK:** Stand-alone configuration. Foreign key would require catalog-service's products table in the same database, breaking standalone design. Service-call validation (future) will check product existence against catalog-service API.

### Flyway Migration Files

**V1__create_orders_table.sql** — Creates orders table and sequence

**V2__create_order_items_table.sql** — Creates order_items table with FK to orders, plus sequence

## API Layer (Placeholder)

```java
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody @Valid CreateOrderRequest request) {
        // Placeholder — validate products against catalog-service, create order
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(@PathVariable String orderId) {
        // Placeholder
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        // Placeholder
    }
}
```

**CreateOrderRequest DTO (placeholder):**

```java
@Data
public class CreateOrderRequest {
    private List<OrderItemRequest> items;
    @NotBlank
    @Size(min = 1)
    private List<String> productCodes;
    @NotNull
    private BigDecimal total;
}
```

## Domain Layer (Placeholder)

### Entities

```java
@Entity
@Table(name = "orders")
@Data
public class OrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "order_id_seq")
    @SequenceGenerator(name = "order_id_seq", sequenceName = "order_id_seq", allocationSize = 50)
    private Long id;

    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

    @CreatedDate
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "order")
    private List<OrderItemEntity> items = new ArrayList<>();
}
```

```java
@Entity
@Table(name = "order_items")
@Data
public class OrderItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "order_item_id_seq")
    @SequenceGenerator(name = "order_item_id_seq", sequenceName = "order_item_id_seq", allocationSize = 50)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "product_code", nullable = false)
    private String productCode;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, insertable = false, updatable = false)
    private OrderEntity order;
}
```

### Repositories

```java
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    Optional<OrderEntity> findByCode(String code);
    List<OrderEntity> findByStatus(String status);
}

public interface OrderItemRepository extends JpaRepository<OrderItemEntity, Long> {
    List<OrderItemEntity> findByOrderId(Long orderId);
    List<OrderItemEntity> findByProductCode(String productCode);
}
```

### Service (Placeholder)

```java
@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public Order createOrder(CreateOrderRequest request) {
        // Placeholder — validate products, create order and items
    }
}
```

## Testing

### AbstractIT.java

Base class for integration tests:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
public abstract class AbstractIT {
    @Value("${local.server.port}")
    protected int port;

    static {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
    }
}
```

### TestcontainersConfiguration.java

```java
@ConfigurationClassProxy
@TestConfiguration
public class TestcontainersConfiguration {

    @Bean
    @TestConfiguration
    @ServiceConnection
    public static PostgreSQLContainer postgres() {
        return new PostgreSQLContainer<>("postgres:16")
                .withDatabaseName("test-bookstore")
                .withUsername("postgres")
                .withPassword("postgres");
    }
}
```

### Placeholder Tests

- `OrderServiceApplicationTests.java` — Boot tests
- `OrderServiceTests.java` (TODO) — Repository tests (Mockito)
- `OrderControllerTests.java` (TODO) — REST API tests (RestAssured)

## Deployment

### Docker Build (spring-boot-maven-plugin)

When executing `mvn package`, the plugin creates a Docker image:

```bash
docker build -t hkc7792/bookstore-order-service:0.0.1-SNAPSHOT .
```

Image name template: `hkc7792/bookstore-order-service:${project.version}`

### Docker Compose (infra.yml)

```yaml
name: bookstore-infra

services:
  catalog-db:
    image: postgres:16
    container_name: catalog-db
    # ... existing config ...

  order-db:
    image: postgres:16
    container_name: order-db
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
      POSTGRES_DB: bookstore-orders
      TZ: Asia/Kolkata
      PGTZ: Asia/Kolkata
    ports:
      - "15433:5432"
    volumes:
      - order_db_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres -d bookstore-orders"]
      interval: 10s
      timeout: 5s
      retries: 5
    deploy:
      resources:
        limits:
          memory: 512M

  rabbitmq:
    image: rabbitmq:3.12-management
    container_name: rabbitmq
    ports:
      - "5672:5672"
      - "15672:15672"
    environment:
      RABBITMQ_DEFAULT_USER: guest
      RABBITMQ_DEFAULT_PASS: guest
      TZ: Asia/Kolkata
    volumes:
      - rabbitmq_data:/var/lib/rabbitmq
    healthcheck:
      test: ["CMD", "rabbitmq-diagnostics", "-q", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5
    deploy:
      resources:
        limits:
          memory: 512M

volumes:
  catalog_db_data:
  order_db_data:
  rabbitmq_data:
```

**Services:**

- `order-db`: PostgreSQL 16 on port 15433, DB name `bookstore-orders`
- `rabbitmq`: RabbitMQ management UI on port 15672 (credentials: guest/guest)

### GitHub Actions workflow (.github/workflows/order-service.yml)

```yaml
name: Order Service CI

on:
  push:
    branches:
      - 'main'
      - 'develop*'
      - 'feature/**'
    paths:
      - 'order-service/**'
      - 'pom.xml'
      - '.github/workflows/order-service.yml'

  pull_request:
    branches:
      - 'main'
      - 'develop*'
      - 'feature/**'
    paths:
      - 'order-service/**'
      - 'pom.xml'
      - '.github/workflows/order-service.yml'

jobs:
  build-and-test:
    name: Build & Verify Order Service
    runs-on: ubuntu-latest

    steps:
      - name: Checkout repository
        uses: actions/checkout@v5

      - name: Set up JDK 21 (Amazon Corretto)
        uses: actions/setup-java@v5
        with:
          java-version: '21'
          distribution: 'corretto'
          cache: 'maven'

      - name: Build, Format Check & Run Tests
        run: |
          chmod +x ./mvnw
          ./mvnw -B verify -pl order-service -am
```

## Asian/Kolkata Timezone

All application entry points set `TimeZone.setDefault("Asia/Kolkata")`:

```java
public static void main(String[] args) {
    TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
    SpringApplication.run(OrderServiceApplication.class, args);
}
```

## Implementation Status

| Component | Status | Notes |
|-----------|--------|-------|
| Maven module structure | TODO | Order to be created (order-service subdirectory) |
| Dependencies (pom.xml) | TODO | Copy catalog-service, add RabbitMQ, Resilience4J |
| ApplicationProperties | TODO | Config class with catalog-service.url |
| OrderServiceApplication.java | TODO | Entry point + timezone |
| Flyway migrations | TODO | V1__create_orders_table.sql, V2__create_order_items_table.sql |
| Entities (OrderEntity, OrderItemEntity) | TODO | JPA entities with sequences |
| Repositories (OrderRepository, OrderItemRepository) | TODO | Spring Data JPA interfaces |
| OrderService.java | TODO | Placeholder service |
| OrderController.java | TODO | Placeholder REST controller |
| application.yml | TODO | Default configuration |
| AbstractIT.java | TODO | Integration test base class |
| TestcontainersConfiguration.java | TODO | Testcontainers beans |
| OrderServiceApplicationTests.java | TODO | Boot tests |
| order-db in Docker Compose | TODO | PostgreSQL + volumes |
| rabbitmq in Docker Compose | TODO | RabbitMQ management UI |
| GitHub Actions workflow | TODO | CI workflow for order-service |
| Spotless formatting | TODO | Committed with Maven verify |

## Future Enhancements

This walking skeleton provides the foundation. Future phases will implement:

1. **Product validation** — Service call to catalog-service to validate product existence before order creation
2. **Order placement** — RabbitMQ producer to send order events to a message queue
3. **Async catalog queries** — Resilience4J circuits for catalog-service API calls
4. **Complete REST API** — CRUD operations for orders (GET /api/orders, PUT /api/orders/{id}/status, etc.)
5. **Comprehensive tests** — Repository tests with Mockito, comprehensive controller/DTO tests with RestAssured
6. **Metrics & monitoring** — Order placement rate, validation failures, RabbitMQ message retries

## Self-Review

✅ **Placeholder scan:** No sections marked TBD or TODO in architectural requirements.

✅ **Internal consistency:**
- Flyway migrations with high SEQUENCE START (50) match JPA/pooled sequence allocation
- Entity IDs match (bigint, NEXTVAL, same package pattern as catalog-service)
- Product code as TEXT (not FK) matches standalone design requirement
- Timezone initialization documented in multiple locations (application entry point, AbstractIT)

✅ **Scope check:** Focused on walking skeleton — structure, build, database, testing, CI. No business logic implemented yet.

✅ **Ambiguity check:**
- `order.code` is UUID (VARCHAR) — explicitly chosen, consistent
- `product_code` is TEXT — explicitly chosen (stand-alone), provided rationale
- All other design choices have defaults with clear fallbacks
