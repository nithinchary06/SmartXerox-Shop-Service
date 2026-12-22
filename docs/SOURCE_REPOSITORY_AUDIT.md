# Source Repository Consolidation Audit

Audit baseline: default branch `main` of the seven service repositories and the platform repository, checked against `modular-monolith-migration`.

## Destination

All application code is consolidated into this repository as one Spring Boot application, one Maven build and one primary MySQL database. Module packages are under `src/main/java/com/smartxerox/`; tests are under the matching `src/test/java/com/smartxerox/` package.

## Source-to-destination mapping

| Source repository | Destination |
|---|---|
| `SmartXerox-Shop-Service` | `shop` |
| `SmartXerox-Document-Service` | `document` |
| `SmartXerox-Pricing-Service` | `pricing` |
| `SmartXerox-Order-Service` | `order` |
| `SmartXerox-Payment-Service` | `payment` |
| `SmartXerox-Printer-Service` | `printer` |
| `SmartXerox-Print-Queue-Service` | `queue` |
| `SmartXerox-Platform` | root Docker Compose, `infrastructure/`, `web/`, `scripts/`, and CI |

The source trees contained 72, 66, 71, 70, 56, 67, 59 and 15 tracked blobs respectively (476 total at audit time). Counts include each source repository's own Maven wrapper/configuration, README, Dockerfile, CI workflow and duplicated platform material; they are not a count of unique application source files.

## Intentional consolidation changes

- Seven `*Application.java` entry points are replaced by the single `ShopServiceApplication` entry point.
- Per-service `HealthController` classes are replaced by module health controllers and the platform health endpoint.
- Per-module `GlobalExceptionHandler` classes are retained as module-specific `*GlobalExceptionHandler` classes to avoid handler collisions.
- Per-service `*SecurityConfig` classes are not copied as competing filter chains. Their module-specific API-key filters are retained and registered through the consolidated security configuration. This requires security regression review before merge.
- Per-service `application.properties` files are consolidated into the single application configuration.
- Per-service Maven builds, Dockerfiles and CI workflows are replaced by the root Maven build, root Dockerfile and root CI workflow.
- Platform `bootstrap.sh` is intentionally retired: it cloned seven independent services and would recreate the microservice layout that this migration replaces.
- Platform `scripts/smoke-test.sh` has been adapted to the single application and added to CI as the customer-to-print end-to-end test.
- Platform Nginx, MySQL initialization, environment example and shop UI are retained under `infrastructure/`, root configuration and `web/`.

## Remaining verification gates

- [ ] The adapted end-to-end smoke test passes on the full Docker Compose stack.
- [ ] Security review verifies every route and module-specific API-key filter, including agent-only print document download and webhook signature validation.
- [ ] Review all module transaction boundaries, especially payment webhook/refund and print failure compensation.
- [ ] Confirm 24-hour document retention removes both private bytes and metadata in a running deployment.
- [ ] Review source history and non-Java files for any source-only behavior not represented in the destination.
- [ ] Merge the migration PR only after all gates pass.

## Recovery policy

All seven source service repositories remain unchanged and are recovery copies. Do not delete them until the destination is merged, CI is green, deployment and end-to-end checks are verified, and a destination backup is confirmed.
