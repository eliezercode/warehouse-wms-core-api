# Warehouse WMS Core API — Inventory architecture pattern samples

[Español](README.md)

This repository is a **sanitized portfolio showcase** of a Java/Spring Boot modular monolith for WMS:
lots, balances, **FEFO**, and picking confirmation. It is **not** a full warehouse product: modules were
pruned so reviewers can scan JWT auth, `*Api` facades, FEFO locking, light CQRS in picking, and
ArchUnit boundaries in minutes.

> Pattern samples only — not production software for any live customer.

## What it demonstrates

| Pattern | Where to look |
|---------|----------------|
| Single stock mutator (`InventoryApi`) | `inventory/InventoryApi.java` + `InventoryApiImpl` |
| FEFO + pessimistic lock + concurrency | `inventory/service/FefoAllocationService.java` |
| Light CQRS (query / confirm / facade) | `picking/service/PickingQueryService`, `PickingConfirmationService`, `PickingService` |
| Document DRAFT → CONFIRMED | `picking/service/PickingConfirmationService.java` |
| Module boundaries (ArchUnit) | `architecture/ModuleBoundaryArchTest.java` |
| JWT + roles + ProblemDetail | `shared/config/SecurityConfig.java`, `GlobalExceptionHandler` |

## CQRS: sample vs original product

In the **original product**, CQRS is applied fully in the picking module:
`PickingQueryService`, `PickingConfirmationService`, `PickingCancellationService`,
`PickingLineBuilder`, assertions, mappers, etc., behind a thin `PickingService` facade.

In **this sample repository** that design was **intentionally collapsed**:

- **Query** (`PickingQueryService`) and **confirm command** (`PickingConfirmationService`)
  plus a **thin facade** (`PickingService`) remain to demonstrate the pattern.
- Cancellation, extra builders, and rich listings are omitted to keep the sample reviewable (~40 classes).

The goal is to show CQRS/SRP fluency without dumping the full monolith into a portfolio repo.

## Modules (4)

Package root: `com.warehouse.core`

| Module | Role |
|--------|------|
| `shared` | JWT, users, exceptions, `DocumentStatus` |
| `product` | Minimal master + `ProductApi` |
| `inventory` | Lots, balances, movements, FEFO, `InventoryApi` |
| `picking` | Draft + FEFO confirmation (light CQRS) |

Cross-module calls go through `*Api` only; `internal` packages stay private (ArchUnit).

### Start-here files

1. `WarehouseWmsCoreApiApplication.java` — entry point
2. `inventory/InventoryApi.java` — stock mutator contract
3. `inventory/service/FefoAllocationService.java` — FEFO + `FOR UPDATE`
4. `picking/service/PickingService.java` — CQRS facade (delegates query/confirm)
5. `picking/service/PickingConfirmationService.java` — command that mutates stock
6. `architecture/ModuleBoundaryArchTest.java` — SHARED / PRODUCT / INVENTORY / PICKING frontiers
7. `db/migration/V1__portfolio_schema.sql` — slim schema

## Stack

- Java 21, Spring Boot 4.x, Maven
- Spring Web, Security (JWT), Validation, Data JPA
- PostgreSQL + Flyway (single V1 migration)
- Actuator health
- ArchUnit + FEFO unit tests + MockMvc picking

## How to explore / run tests

Requirements: **Java 21**, Maven 3.9+. PostgreSQL only if you boot the app.

```bash
cp .env.example .env   # set JWT_SECRET (openssl rand -base64 32)
./mvnw -q test
```

Class budget: **~40** files under `src/main/java`.

## Intentionally omitted

Receipts, returns, adjustments, CSV reports, client/supplier masters, cancellation,
manual lot assignment, and the remaining CQRS picking services from the original product.
Those flows share the same document lifecycle and `InventoryApi`.

## License / intent

Architecture portfolio artifact. Do not treat secrets in `.env.example` as real credentials.
