# backend-modern (the "after")

The modernized catalog service: **Spring Boot 3.5**, Spring Data JPA on Hibernate 6.6, Flyway, and
an executable JAR on the `jakarta.*` stack. It is the target of the migration documented in the
[root README](../README.md#backend-migration-decision-by-decision) and serves the same REST contract
as [`../backend-legacy`](../backend-legacy) — the shared suite in [`../contract`](../contract) proves it.

What it shows, idiomatically for Java 17 / Boot 3:

- **Spring Data JPA** repositories (derived queries, `@Query` JPQL in text blocks, and
  `JpaSpecificationExecutor` + `Specification` for the dynamic product filter) — no DAO code.
- **Record DTOs** mapped by **MapStruct**; entities are mapped to DTOs inside the transaction, so
  `open-in-view` stays off.
- **RFC 9457 `ProblemDetail`** error bodies via one `@RestControllerAdvice`.
- **Flyway** owns the schema; `ddl-auto=validate` keeps the entities and migrations honest.
- A **transactional outbox** on order placement (`outbox/`) — see the root README's
  [event-driven seam](../README.md#an-event-driven-seam-modern-backend).
- **springdoc-openapi** → Swagger UI at `/swagger-ui.html`.

## Run it

`docker compose up --build` from the repository root serves it on MySQL — the modern UI at
<http://localhost>, its API and Swagger at <http://localhost:8080>.

Tests run on H2 (`ModernCatalogIT`) and a Testcontainers MySQL 8 (`CatalogMySqlIT`), plus an
`OutboxIT` covering the event seam.
