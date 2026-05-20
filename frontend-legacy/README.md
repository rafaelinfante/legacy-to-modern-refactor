# catalog-frontend-legacy (the "before")

**This is an AngularJS 1.8.3 app, deliberately frozen in the 2015 idiom.** It mirrors the modern
client in [`../frontend-modern`](../frontend-modern) — list products with search and pagination,
place an order — but written the way the framework was used a decade ago, against the same `/api`
served by [`../backend-legacy`](../backend-legacy) (the Spring MVC WAR on Tomcat 9).

So these are **on purpose**, not neglect:

- one `angular.module(...).config()/.run()` bootstrap, with hashbang routes via **ngRoute**
- `$scope` controllers and the **digest cycle** for change detection (no signals, no zones to drop)
- an `$http` **factory** for the API, returning promises consumed with `.then(...)`
- `ng-repeat` / `ng-model` / `ng-click` and two-way binding throughout
- the AngularJS **`currency` filter** and string interpolation in `.html` partials
- **no bundler** — plain `<script>` tags and a vendored `angular.min.js`; the dependencies are
  declared in `bower.json` (the period toolchain)

**The dependencies are intentionally not updated.** AngularJS reached end-of-life in January 2022;
upgrading it isn't the point — the point is the side-by-side with the modern client, and the
[frontend migration table](../README.md#frontend-migration) maps each old pattern to its Angular 20
replacement. Because it is frozen and EOL it is excluded from Dependabot, and it is a demo against
the seeded API only — it must never point at real data.

## Run it

These are static files served by nginx, which also proxies `/api` to the backend, so the simplest
way is the whole stack: from the repository root run `docker compose up --build`, then open
<http://localhost:8090>. (The modern client is on <http://localhost>.)
