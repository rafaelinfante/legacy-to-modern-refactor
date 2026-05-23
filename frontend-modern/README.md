# catalog-frontend-modern (the "after")

The modern client: **Angular 20** — standalone components, signals, **zoneless** change detection,
the built-in control flow (`@for` / `@if`), `inject()`, and a typed `HttpClient` service. It lists
products with search and pagination and places orders against the modern API.

It is the rewrite of [`../frontend-legacy`](../frontend-legacy) (AngularJS 1.8.3); the
[frontend migration table](../README.md#frontend-migration) maps each old pattern to its modern
replacement.

## Run it

The simplest way is the whole stack at once — from the repository root, `docker compose up --build`
builds this app, serves it behind nginx on <http://localhost>, and proxies `/api` to the API
container. No Node toolchain needed.

For local development with live reload, start the API (`docker compose up backend-modern`, or
`mvn -pl backend-modern spring-boot:run` from the repo root) and then the dev server:

```bash
cd frontend-modern && npm install && npm start
# http://localhost:4200  (dev proxy forwards /api to :8080)
```

`npm run build` produces a production bundle in `dist/`.

## How it's wired

- `catalog.service.ts` — `HttpClient` calls to `/api/products` and `/api/orders`.
- `app.ts` — a signal-based, zoneless component: load products, "Buy one" places an order and reloads.
- `proxy.conf.json` — forwards `/api` to the backend during `ng serve`, so there are no CORS
  concerns in development.
