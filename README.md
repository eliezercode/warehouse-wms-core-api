# Warehouse WMS Core API — Muestras de patrones de inventario

[English](README.en.md)

Este repositorio es un **portafolio sanitizado** de un monolito modular Java/Spring Boot para WMS:
lotes, saldos, **FEFO** y confirmación de picking. **No** es un producto de almacén ejecutable completo:
los módulos se redujeron para que un revisor vea en minutos auth JWT, fachadas `*Api`, FEFO con lock,
CQRS ligero en picking y ArchUnit.

> Solo muestras de patrones — no es software de producción para ningún cliente en vivo.

## Qué demuestra

| Patrón | Dónde mirar |
|--------|-------------|
| Mutador único de stock (`InventoryApi`) | `inventory/InventoryApi.java` + `InventoryApiImpl` |
| FEFO + lock pesimista + concurrencia | `inventory/service/FefoAllocationService.java` |
| CQRS ligero (query / confirm / fachada) | `picking/service/PickingQueryService`, `PickingConfirmationService`, `PickingService` |
| Documento DRAFT → CONFIRMED | `picking/service/PickingConfirmationService.java` |
| Fronteras de módulo (ArchUnit) | `architecture/ModuleBoundaryArchTest.java` |
| JWT + roles + ProblemDetail | `shared/config/SecurityConfig.java`, `GlobalExceptionHandler` |

## CQRS: sample vs producto original

En el **producto original** el patrón CQRS se aplica de forma plena en el módulo picking:
`PickingQueryService`, `PickingConfirmationService`, `PickingCancellationService`,
`PickingLineBuilder`, assertions, mappers, etc., detrás de una fachada `PickingService`.

En **este repositorio de muestra** ese diseño se **colapsó a propósito**:

- Se mantienen **query** (`PickingQueryService`) y **comando de confirmación** (`PickingConfirmationService`)
  más una **fachada delgada** (`PickingService`) para demostrar el patrón.
- Se omiten cancelación, builders extra y listados ricos para no inflar el sample (~40 clases).

La intención es mostrar que conozco CQRS y SRP, sin convertir el portfolio en un dump del monolito completo.

## Módulos (4)

Raíz de paquetes: `com.warehouse.core`

| Módulo | Rol |
|--------|-----|
| `shared` | JWT, usuarios, excepciones, `DocumentStatus` |
| `product` | Maestro mínimo + `ProductApi` |
| `inventory` | Lotes, saldos, movimientos, FEFO, `InventoryApi` |
| `picking` | Borrador + confirmación FEFO (CQRS ligero) |

Las llamadas entre módulos pasan solo por `*Api`; los paquetes `internal` permanecen privados (ArchUnit).

### Archivos para empezar

1. `WarehouseWmsCoreApiApplication.java` — punto de entrada
2. `inventory/InventoryApi.java` — contrato del mutador de stock
3. `inventory/service/FefoAllocationService.java` — FEFO + `FOR UPDATE`
4. `picking/service/PickingService.java` — fachada CQRS (delega query/confirm)
5. `picking/service/PickingConfirmationService.java` — comando que muta stock
6. `architecture/ModuleBoundaryArchTest.java` — fronteras SHARED / PRODUCT / INVENTORY / PICKING
7. `db/migration/V1__portfolio_schema.sql` — schema reducido

## Stack

- Java 21, Spring Boot 4.x, Maven
- Spring Web, Security (JWT), Validation, Data JPA
- PostgreSQL + Flyway (una sola migración V1)
- Actuator health
- Tests ArchUnit + unit FEFO + MockMvc picking

## Cómo explorar / ejecutar tests

Requisitos: **Java 21**, Maven 3.9+. PostgreSQL solo si arrancas la app.

```bash
cp .env.example .env   # configura JWT_SECRET (openssl rand -base64 32)
./mvnw -q test
```

Presupuesto de clases: **~40** archivos bajo `src/main/java`.

## Omitido a propósito

Recepciones, devoluciones, ajustes, reportes CSV, maestros de cliente/proveedor, anulación,
asignación manual de lote, y el resto de servicios CQRS de picking del producto original.
Esos flujos siguen el mismo ciclo documental y el mismo `InventoryApi`.

## Licencia / intención

Artefacto de portafolio de arquitectura. No trates los secretos de `.env.example` como credenciales reales.