# Car Wash Management API

REST API for vehicle wash center management — built with Java 21, Spring Boot 3, Maven.

## Setup & Run

**Prerequisites:** Java 21, Maven 3.9+

```bash
# Clone and enter the project
cd LavadoVehiculos

# Run with H2 (dev profile — default)
mvn spring-boot:run

# Run with PostgreSQL (prod profile)
mvn spring-boot:run -Dspring-boot.run.profiles=prod

# Build (skip tests)
mvn clean package -DskipTests

# Run all tests
mvn test
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 console (dev): http://localhost:8080/h2-console  
  JDBC URL: `jdbc:h2:mem:carwashdb`, User: `sa`, Password: *(empty)*

### PostgreSQL configuration (prod profile)

Set the following environment variables before running:

| Variable | Default | Description |
|---|---|---|
| `DB_HOST` | localhost | Database host |
| `DB_PORT` | 5432 | Database port |
| `DB_NAME` | carwashdb | Database name |
| `DB_USER` | carwash | Database user |
| `DB_PASSWORD` | carwash | Database password |

---

## Entity Diagram (ASCII)

```
┌─────────────┐       ┌─────────────┐       ┌──────────────────┐
│   Client    │1────<*│   Vehicle   │1────<*│  ServiceOrder    │
│─────────────│       │─────────────│       │──────────────────│
│ id          │       │ id          │       │ id               │
│ fullName    │       │ licensePlate│       │ vehicle_id (FK)  │
│ email       │       │ brand       │       │ status           │
│ phone       │       │ model       │       │ createdAt        │
│ createdAt   │       │ year        │       │ updatedAt        │
│ active      │       │ vehicleType │       │ notes            │
└─────────────┘       │ client_id   │       └──────────────────┘
                      └─────────────┘              │1
                                                   │
                               ┌───────────────────┼──────────────┐
                               │*                                 │*
                    ┌──────────────────┐        ┌──────────────────┐
                    │   OrderItem      │        │    Payment       │
                    │──────────────────│        │──────────────────│
                    │ id               │        │ id               │
                    │ serviceOrder_id  │        │ serviceOrder_id  │
                    │ serviceCatalog_id│        │ amount           │
                    │ quantity         │        │ paymentMethod    │
                    │ unitPrice        │        │ paidAt           │
                    │ discount         │        │ reference        │
                    │ subtotal*        │        └──────────────────┘
                    └──────────────────┘
                           │*
                           │
                    ┌──────────────────┐
                    │  ServiceCatalog  │
                    │──────────────────│
                    │ id               │
                    │ name             │
                    │ description      │
                    │ serviceType      │
                    │ basePrice        │
                    │ active           │
                    └──────────────────┘

* subtotal = unitPrice × quantity − discount (computed, not stored)
```

---

## API Endpoints

### Clients `/api/v1/clients`

| Method | Path | Description |
|---|---|---|
| POST | `/` | Create client |
| GET | `/` | List active clients (paginated) |
| GET | `/{id}` | Get client with vehicles |
| PUT | `/{id}` | Update client |
| DELETE | `/{id}` | Soft-delete client |

### Vehicles `/api/v1/vehicles`

| Method | Path | Description |
|---|---|---|
| POST | `/` | Register vehicle |
| GET | `/` | List all vehicles |
| GET | `/{id}` | Get vehicle |
| GET | `/client/{clientId}` | Vehicles by client |

### Service Catalog `/api/v1/services`

| Method | Path | Description |
|---|---|---|
| POST | `/` | Create service |
| GET | `/` | List active services |
| PUT | `/{id}` | Update service |
| PATCH | `/{id}/toggle` | Enable/disable service |

### Orders `/api/v1/orders`

| Method | Path | Description |
|---|---|---|
| POST | `/` | Create order |
| GET | `/` | List orders (`?status=&vehicleId=`) |
| GET | `/{id}` | Full order detail |
| PATCH | `/{id}/status` | Advance status |
| POST | `/{id}/items` | Add item |
| DELETE | `/{id}/items/{itemId}` | Remove item |
| POST | `/{id}/cancel` | Cancel order |

### Payments `/api/v1/payments`

| Method | Path | Description |
|---|---|---|
| POST | `/order/{orderId}` | Register payment |
| GET | `/order/{orderId}` | List payments for order |

---

## Design Decisions

### Why `OrderItem` stores `unitPrice` instead of reading it from `ServiceCatalog`

`ServiceCatalog.basePrice` is the **current** catalog price. When an order is created, the item records the price at that moment as `unitPrice`. This is a **price snapshot** — if the catalog price is updated later, historical orders remain accurate. Without this, recalculating order totals after a price change would produce wrong results.

### Why status transitions are validated in the service layer

The valid flow (`REGISTERED → IN_PROCESS → FINISHED → DELIVERED`, with `CANCELLED` allowed from `REGISTERED` or `IN_PROCESS`) is a **business rule**, not a database constraint. Putting it in the service layer means:

1. It is tested with real business-logic tests, not just constraint violations.
2. It produces a meaningful error message (`InvalidStatusTransitionException` → 422).
3. It can evolve independently of the schema (e.g., adding an `ON_HOLD` state doesn't require a migration).

### Prepared for future promotions / surcharges (Strategy pattern hint)

`OrderItem.discount` already supports per-item discounts. The natural next step is to introduce a `PricingStrategy` interface:

```java
interface PricingStrategy {
    BigDecimal apply(BigDecimal basePrice, int quantity);
}
```

`ServiceOrder.getTotal()` currently reduces over `item.getSubtotal()`. Injecting strategies there (percentage discounts, bundle pricing, loyalty surcharges) requires no structural change — only adding implementations and wiring them at order-creation time.

### Why soft delete on `Client` instead of hard delete

Deleting a client row would cascade (or violate FK constraints) to their `Vehicle`s, and transitively to all `ServiceOrder`s, `OrderItem`s, and `Payment`s — destroying financial history. Soft delete (`active = false`) keeps all historical data intact for reporting while hiding the client from active queries.

---

## Seed Data (`data.sql`)

Loaded automatically on H2 startup:

- **3 clients** — Carlos Ramírez, María González, Luis Pérez
- **6 vehicles** — 2 CAR (client 1), 1 MOTORCYCLE + 1 TRUCK (client 2), 1 VAN + 1 CAR (client 3)
- **5 catalog services** — Basic Wash, Full Wash, Interior Cleaning, Engine Degreasing, Premium Polish
- **2 orders** — Order 1 (FINISHED, 2 items, 2 payments totalling 110 000 COP); Order 2 (REGISTERED, 1 item)
"# LavadoVehiculos" 
