# backend-legacy (the "before")

**This module is intentionally dated.** It is the starting point of the migration documented in
the [root README](../README.md#backend-migration-decision-by-decision) — a faithful late-javax-era
Spring MVC application (Spring Framework 5.3, Hibernate 5.6), not modern code in disguise.

So the patterns below are **deliberate**, not oversights:

- `HibernateTemplate` / `HibernateDaoSupport` DAOs with **HQL strings** and ordinal `?0` parameters
- `DetachedCriteria` for dynamic queries and **hand-rolled pagination** (`setFirstResult/MaxResults` plus a separate `COUNT`)
- **XML** configuration (`web.xml`, `applicationContext.xml`, `dispatcher-servlet.xml`) and `HibernateTransactionManager`
- `@Type("yes_no")`, `hbm2ddl.auto=create` + `import.sql`, and an `OpenSessionInViewFilter`
- WAR packaging on a `javax.*` servlet stack — it runs on **Tomcat 9** in `docker compose`

Every one of these maps to a modern replacement in [`../backend-modern`](../backend-modern); the
side-by-side is the whole point of the repository, and the shared suite in
[`../contract`](../contract) proves the two behave identically.

It defaults to in-memory H2 (no database to install) and is exercised on both engines:
`LegacyCatalogIT` runs the contract on H2 and `LegacyMySqlIT` runs the same contract on a real
MySQL 8 (via the Testcontainers JDBC URL), matching the modern module's coverage.

## Run it

`docker compose up --build` from the repository root serves it as a WAR on Tomcat 9 — the legacy UI
at <http://localhost:8090>, its API at <http://localhost:8081>.
