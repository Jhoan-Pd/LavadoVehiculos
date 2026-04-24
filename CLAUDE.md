# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Vehicle wash center management REST API — Spring Boot 3 + Java 21 + Maven.

## Commands

```bash
# Run application (H2 dev profile by default)
mvn spring-boot:run

# Run with production profile (PostgreSQL)
mvn spring-boot:run -Dspring-boot.run.profiles=prod

# Build (skip tests)
mvn clean package -DskipTests

# Run all tests
mvn test

# Run a single test class
mvn test -Dtest=ClientControllerTest

# Run a single test method
mvn test -Dtest=ClientControllerTest#shouldCreateClient
```

Swagger UI: http://localhost:8080/swagger-ui.html  
H2 console (dev): http://localhost:8080/h2-console

## Architecture

**Root package:** `com.carwash`

| Layer | Package | Role |
|---|---|---|
| Controllers | `controller/` | HTTP routing only — no business logic |
| Services | `service/` | All business rules, `@Transactional` on every method |
| Repositories | `repository/` | JPA derived queries or `@Query`; no raw SQL |
| Entities | `entity/` | JPA-mapped domain objects |
| DTOs | `dto/` | Records; separate Request/Response classes per action |
| Mappers | `mapper/` | MapStruct interfaces (generated at compile time) |
| Enums | `enums/` | `VehicleType`, `OrderStatus`, `PaymentMethod`, `ServiceType` |
| Exceptions | `exception/` | Custom exceptions + `GlobalExceptionHandler` |
| Config | `config/` | OpenAPI bean, any Spring beans |

## Domain model & key relationships

```
Client (1) ──< Vehicle (many)
Vehicle (1) ──< ServiceOrder (many)
ServiceOrder (1) ──< OrderItem (many)
ServiceOrder (1) ──< Payment (many)
OrderItem >── ServiceCatalog
```

**Client** has a soft-delete `active` flag; hard deletes are not used so historical orders remain intact.

**OrderItem** stores `unitPrice` as a snapshot of the catalog price at order time — `ServiceCatalog.basePrice` can change later without corrupting past orders.

**Order total** is computed as `SUM(unitPrice * quantity - discount)` across all `OrderItem`s. No stored total field on `ServiceOrder`.

## Business rules (enforced in service layer)

1. A vehicle must exist before an order can be created for it.
2. Items cannot be added to a `CANCELLED` or `DELIVERED` order.
3. Items can only be removed from an order in `REGISTERED` status.
4. Payment can only be registered when order status is `FINISHED`.
5. Payment amount must be > 0 and ≤ remaining order balance.
6. Valid status transitions only:
   - `REGISTERED → IN_PROCESS → FINISHED → DELIVERED`
   - `CANCELLED` allowed from `REGISTERED` or `IN_PROCESS` only
   - All other transitions throw `InvalidStatusTransitionException`

## Exception handling

`GlobalExceptionHandler` (`@RestControllerAdvice`) returns a uniform error body for all errors:

```json
{
  "timestamp": "...",
  "status": 404,
  "error": "Not Found",
  "message": "Vehicle not found with id: 5",
  "path": "/api/v1/orders"
}
```

Custom exceptions: `ResourceNotFoundException` (→ 404), `BusinessRuleException` (→ 422), `InvalidStatusTransitionException` (→ 422).

## Spring profiles

| Profile | DB | Activated by |
|---|---|---|
| `dev` (default) | H2 in-memory | default / `spring.profiles.active=dev` |
| `prod` | PostgreSQL | `spring.profiles.active=prod` |

`data.sql` seeds 3 clients, 6 vehicles, 5 catalog services, 2 orders with items and payments — runs automatically on H2 startup.

## Testing

Integration tests use `@SpringBootTest` + `MockMvc` against H2. One integration test class per controller. No mocking of the database — tests hit the full Spring context with H2.

## MapStruct notes

MapStruct generates mapper implementations at compile time via annotation processing. If IDE shows "cannot find symbol" on mapper beans after adding a new mapper, run `mvn compile` to regenerate. Mapper interfaces must be annotated `@Mapper(componentModel = "spring")`.
