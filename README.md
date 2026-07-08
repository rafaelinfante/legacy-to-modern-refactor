# legacy-to-modern-refactor

[![CI](https://github.com/rafaelinfante/legacy-to-modern-refactor/actions/workflows/ci.yml/badge.svg)](https://github.com/rafaelinfante/legacy-to-modern-refactor/actions/workflows/ci.yml)
[![CodeQL](https://github.com/rafaelinfante/legacy-to-modern-refactor/actions/workflows/codeql.yml/badge.svg)](https://github.com/rafaelinfante/legacy-to-modern-refactor/actions/workflows/codeql.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-20-DD0031?logo=angular&logoColor=white)
![AngularJS](https://img.shields.io/badge/AngularJS-1.8%20(legacy)-E23237?logo=angularjs&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![Testcontainers](https://img.shields.io/badge/Testcontainers-tested-291A38)

The same product-catalog application built **twice, top to bottom** — a *legacy* stack and a
*modern* stack — so the migration I lead at work is a real, runnable before/after rather than a
description. A shared HTTP contract suite proves the two **backends behave identically**, and the
two **front ends** show the same UI in the old idiom and the new one.

- **Legacy stack** — AngularJS 1.8.3 → Spring MVC 5.3 (`HibernateTemplate`, HQL, XML) as a WAR on Tomcat 9 (`javax`).
- **Modern stack** — Angular 20 → Spring Boot 3.5 (Spring Data JPA, Flyway) as an executable JAR (`jakarta`), on MySQL.

The interesting part isn't either app on its own — it's the diff between them, documented decision
by decision below.

---

## What's in the repo

```
legacy-to-modern-refactor/          Maven multi-module (Java 17) + two front ends
├── backend-legacy/    Spring Framework 5.3.39 · Hibernate 5.6 · HibernateTemplate · XML · WAR · javax
├── backend-modern/    Spring Boot 3.5.16 · Spring Data JPA · Hibernate 6.6 · Flyway · outbox · jakarta
├── frontend-legacy/   AngularJS 1.8.3 single-page client — the "before"
├── frontend-modern/   Angular 20 single-page client (signals, zoneless) — the "after"
├── contract/          REST-Assured scenarios both backends must satisfy (the equivalence harness)
└── coverage/          JaCoCo aggregate report
```

Both backends expose the **same REST API** over the same domain — categories, products, customers,
orders (with an order state machine), stock management, and two reporting queries:

| Verb | Path | Notes |
|------|------|-------|
| `POST` | `/api/products` | create (201) |
| `GET` | `/api/products/{id}` | |
| `PUT` | `/api/products/{id}` | |
| `GET` | `/api/products` | `?q=&categoryId=&inStock=&minPrice=&maxPrice=&page=&size=` |
| `GET` | `/api/products/low-stock` | `?threshold=` |
| `POST` | `/api/orders` | place order — validates and decrements stock, transactional |
| `GET` | `/api/orders/{id}` | |
| `GET` | `/api/orders` | `?status=&customerId=&page=&size=` |
| `POST` | `/api/orders/{id}/pay` `…/ship` `…/cancel` | state transitions; cancel restocks |
| `GET` | `/api/reports/top-products` | best sellers (aggregate query) |
| `GET` | `/api/reports/revenue-by-category` | revenue per category (aggregate query) |

The modern backend adds one endpoint outside the shared contract — `GET /api/events`, a window onto
its transactional outbox (see [the event-driven seam](#an-event-driven-seam-modern-backend)).

---

## Run it

One command builds everything from source **inside the images** and starts both full stacks plus
MySQL — no Java, Node, or Maven needed locally:

```bash
docker compose up --build
```

| | URL | Stack |
|---|---|---|
| **Modern UI** | <http://localhost> | Angular 20 → Spring Boot, on MySQL |
| **Legacy UI** | <http://localhost:8090> | AngularJS 1.8.3 → Spring MVC WAR on Tomcat 9, on H2 |
| Modern API | <http://localhost:8080> · Swagger at `/swagger-ui.html` | Spring Boot |
| Legacy API | <http://localhost:8081> | Spring MVC WAR |

Each front-end container waits for its backend to report healthy, so once the command settles both
UIs work — no manual wiring. The first build is slow (it compiles the WAR, the JAR, and the Angular
bundle); later runs are cached.

Hitting the API directly (seeded with category id `1` and customer id `1`):

```bash
# place an order on the modern API, then read the best-sellers report
curl -s -X POST localhost:8080/api/orders -H 'Content-Type: application/json' \
  -d '{"customerId":1,"lines":[{"sku":"BOOK-CLEAN-ARCH","quantity":2}]}'
curl -s localhost:8080/api/reports/top-products
```

---

## Backend migration, decision by decision

The same request flow, before and after.

**Legacy** — a WAR on Tomcat 9, `javax.*`:

```mermaid
flowchart LR
  browser["browser"] -->|"/api"| ds["DispatcherServlet"]
  ds --> ctl["@Controller"]
  ctl --> svc["@Service<br/>@Transactional"]
  svc --> dao["HibernateDaoSupport<br/>HibernateTemplate"]
  dao --> q["HQL · DetachedCriteria"]
  q --> sf["SessionFactory"]
  sf --> db[("H2")]
```

Schema comes from `hbm2ddl` + `import.sql`, and lazy loads are kept open by an `OpenSessionInViewFilter`.

**Modern** — an executable JAR (embedded Tomcat 10), `jakarta.*`:

```mermaid
flowchart LR
  browser["browser"] -->|"/api"| rc["@RestController<br/>records · ProblemDetail"]
  rc --> svc["@Service<br/>@Transactional"]
  svc --> jpa["Spring Data JPA<br/>+ Specifications"]
  jpa --> em["EntityManager"]
  em --> db[("MySQL")]
  svc -.->|"same tx"| ob[("outbox_event")]
  ob --> relay["@Scheduled relay"]
  relay --> lis["event listener"]
  classDef seam fill:#fde68a,stroke:#b45309,color:#3b2f00;
  class ob,relay,lis seam;
```

Schema is owned by Flyway, DTOs are mapped by MapStruct, and the API is documented with OpenAPI / Swagger UI. The highlighted path is the [event-driven seam](#an-event-driven-seam-modern-backend) the legacy backend never had.

Each row below is something that changed and why:

| Concern | Legacy (Spring 5.3 / Hibernate 5.6) | Modern (Spring Boot 3.5 / Spring Data JPA) |
|---|---|---|
| **Namespace** | `javax.*` (Servlet 4, JPA 2.2, Validation 2.0) | `jakarta.*` — a hard, all-or-nothing cutover |
| **Wiring** | `web.xml` + `applicationContext.xml` + `dispatcher-servlet.xml` | `@SpringBootApplication` + auto-configuration |
| **Server / packaging** | WAR deployed to Tomcat 9 | embedded Tomcat 10, single executable JAR |
| **Data access** | `HibernateDaoSupport` + `HibernateTemplate` | `JpaRepository` interfaces — zero implementation code |
| **Queries** | HQL **strings** (`from Product p where p.sku = ?0`) | derived methods + `@Query` JPQL (text blocks) |
| **Dynamic filtering** | `DetachedCriteria` (deprecated in Hibernate 5) | `JpaSpecificationExecutor` + `Specification` |
| **Pagination** | manual `setFirstResult/MaxResults` + a separate `COUNT` | `Pageable` / `Page` |
| **Transactions** | `HibernateTransactionManager` + `<tx:annotation-driven/>` (XML) | auto-configured `JpaTransactionManager` + `@Transactional` |
| **Lazy loading** | `OpenSessionInViewFilter` (an anti-pattern) | `open-in-view: false`; map to DTOs inside the transaction |
| **Boolean mapping** | `@Type("yes_no")` (string-based, removed in Hibernate 6) | `@Convert(converter = YesNoConverter.class)` |
| **Schema** | `hbm2ddl.auto=create` + `import.sql` | Flyway versioned migrations; `ddl-auto=validate` |
| **Validation** | `javax.validation` + Hibernate Validator 6 | `jakarta.validation` + Hibernate Validator 8 |
| **Error responses** | hand-rolled error JSON via `@ControllerAdvice` | RFC 9457 `ProblemDetail` |
| **DTOs / mapping** | hand-written classes, mapped by hand | Java **records** + **MapStruct** |
| **API docs** | none | springdoc-openapi → Swagger UI |
| **Tests** | none retained | JUnit 5 + Testcontainers + the shared contract suite |

The boundary between the two is the single most important fact of the whole migration:
**Spring 5 (javax) and Spring Boot 3 (jakarta) cannot run in the same JVM.** That's why it's a
per-application cutover, not a gradual one — and why the two backends are genuinely separate, each
booted in its own test JVM.

### Pitfalls worth calling out

- **HQL is just a string** — no compile-time checking; a typo or a `?0`-vs-`:name` mistake only
  blows up at runtime. Spring Data's derived methods and `@Query` validation move most of that left.
- **Hibernate 6 changed defaults**: ordinal parameters became 1-based, the legacy
  `org.hibernate.Criteria` API was removed (only JPA Criteria remains), `@Type`/`@TypeDef` gave way
  to `@Convert`/`@JdbcTypeCode`, and per-entity sequence generators (`allocationSize=50`) replaced
  the shared `hibernate_sequence` — sidestepped here with identity columns.
- **`ddl-auto` and Flyway fight** if you let them: Flyway owns the schema, Hibernate only `validate`s it.
- **A hand-written parent must do what `spring-boot-starter-parent` does** — notably the
  `-parameters` compiler flag (Spring 6 dropped the bytecode parameter-name fallback) and pointing
  Failsafe at `target/classes` rather than the repackaged fat JAR.
- **The MySQL driver coordinate changed** from `mysql:mysql-connector-java` to `com.mysql:mysql-connector-j`.

---

## Frontend migration

The same before/after on the client. [`frontend-legacy/`](frontend-legacy) is an AngularJS 1.8.3
SPA frozen in the 2015 idiom; [`frontend-modern/`](frontend-modern) is the Angular 20 rewrite. Both
do the same thing — browse products with search and pagination, place an order — against the same
`/api`.

| Concern | Legacy (AngularJS 1.8) | Modern (Angular 20) |
|---|---|---|
| **Change detection** | `$scope` + digest cycle | signals + **zoneless** (no zone.js) |
| **Components** | controllers on `$scope` | standalone components |
| **HTTP** | `$http` factory + promises | typed `HttpClient` + RxJS |
| **Iteration** | `ng-repeat` | `@for` (built-in control flow) |
| **Binding** | `ng-model` two-way everywhere | explicit signals / reactive forms |
| **Routing** | `ngRoute` (hashbang URLs) | Angular Router |
| **Tooling** | Bower / Grunt, `<script>` tags | Angular CLI / esbuild |
| **Language** | untyped JavaScript | TypeScript |
| **Bootstrap** | `angular.module(...).config()/.run()` | `bootstrapApplication(App, appConfig)` |

A real incremental migration doesn't rewrite in one jump: you run the two side by side with
**ngUpgrade** (a hybrid AngularJS + Angular app), move one route or component at a time, and drop
the AngularJS bootstrap once nothing depends on it. This repo shows the two endpoints of that path,
not the hybrid in between.

---

## How "identical behavior" is proven

The scenarios live once, in `contract/`, as an abstract REST-Assured suite
(`AbstractCatalogContract`) that reads a base URL. Each backend extends it from its own test
classpath and runs it against its own running server, on two databases — **four targets** in all:

- `LegacyCatalogIT` — the legacy WAR (embedded Jetty 9.4) on H2
- `LegacyMySqlIT` — the legacy WAR on a real MySQL 8 (Testcontainers)
- `ModernCatalogIT` — the modern app (`@SpringBootTest`) on H2
- `CatalogMySqlIT` — the modern app on a real MySQL 8 (Testcontainers)

The same assertions — status codes, success payloads, and state-machine semantics — pass against
all four; `mvn verify` runs them with no shell orchestration, because each app boots inside its own
test JVM. (This also demonstrates the headline fact above: javax and jakarta can't share a JVM, so
each app gets its own.)

The one place the contract deliberately does **not** assert equality is the *shape* of error
bodies — that's the intentional upgrade (hand-rolled JSON on the legacy side, RFC 9457
`ProblemDetail` on the modern side). The status codes still match.

---

## An event-driven seam (modern backend)

The modern backend gains one capability the legacy one never had, outside the shared contract on
purpose — a glimpse of where the architecture goes *after* the like-for-like migration.

Placing an order writes an `outbox_event` row in the **same transaction** as the order, so "the
order was saved" and "an event was emitted" are atomic. A `@Scheduled` relay then publishes pending
rows to an in-process listener and marks them published; if a listener fails, the batch rolls back
and the rows stay pending, so delivery is at-least-once. Swapping that listener for a Kafka or
RabbitMQ producer is the only change needed to go distributed. `GET /api/events` exposes the outbox.

---

## Testing

```bash
mvn verify            # unit tests + all integration tests + aggregate coverage
```

- Unit tests cover the order/stock rules in isolation; an integration test proves the outbox event
  is written in the order transaction and then published by the relay.
- The shared contract runs against all **four** targets above (Testcontainers needs a running Docker
  daemon; GitHub-hosted CI runners have one).
- JaCoCo writes an aggregate report to `coverage/target/site/jacoco-aggregate/` — line coverage **86%**.
- CI also builds the Angular app (Node 22) and syntax-checks the AngularJS sources.

---

## Tech stack

**Legacy backend:** Spring Framework 5.3.39, Hibernate ORM 5.6, Hibernate Validator 6, Jackson 2.13,
Servlet 4 (javax), Commons DBCP2, H2, **WAR on Tomcat 9** (embedded Jetty 9.4 for tests).

**Modern backend:** Spring Boot 3.5.16 (Spring 6.2, Hibernate 6.6), Spring Data JPA, Flyway,
MapStruct, Lombok (entities only), springdoc-openapi, Bean Validation 3.1, a transactional outbox,
MySQL 8 / H2.

**Front ends:** AngularJS 1.8.3 — the frozen legacy SPA (`$scope`, `$http`, ngRoute, Bower) — and
Angular 20 — the modern rewrite (standalone, signals, **zoneless**, built-in control flow, RxJS,
TypeScript 5.9).

**Build, run & quality:** Maven multi-module, JUnit 5, Mockito, AssertJ, REST Assured, Testcontainers,
JaCoCo, Docker Compose, nginx, Node 22 / Angular CLI, GitHub Actions, CodeQL, Dependabot.

## What I'd do next

- Publish the outbox events to a real broker (Kafka or RabbitMQ) behind the existing listener, with
  a consumer that updates a read model.
- Add an OpenRewrite recipe that performs the `javax` → `jakarta` cutover, so the legacy → modern
  step is reproducible rather than hand-applied.
- Grow the modern client (an order-history view, component tests) and demonstrate the **ngUpgrade**
  hybrid as the intermediate step between the two front ends.
