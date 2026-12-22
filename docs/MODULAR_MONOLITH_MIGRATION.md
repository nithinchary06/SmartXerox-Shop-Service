# SmartXerox Modular Monolith Migration

## Decision

SmartXerox will be delivered as one Spring Boot 3.4.5 application on Java 17, in the existing `SmartXerox-Shop-Service` repository. The seven other repositories are migration sources only and must remain available until the consolidated application is built, tested, and verified.

## Target package boundaries

All modules live under `com.smartxerox`:

- `shop`: shop registration, public lookup, availability, QR generation.
- `document`: private document upload/storage, PDF validation, malware scanning, document lifecycle.
- `pricing`: pricing profiles and quote calculation.
- `order`: order lifecycle and coordination.
- `payment`: payment initiation, gateway abstraction, webhook verification, refunds.
- `printer`: printer registration/readiness and paper inventory.
- `printqueue`: print jobs, dispatch, agent updates, print execution coordination.
- `shared`: cross-module contracts and genuinely shared infrastructure only.

Each business module owns its controllers, application services, domain model, repositories, DTOs, and module-specific exceptions. A module must not access another module's repositories directly.

## Runtime and persistence

- One Spring Boot application entry point under `com.smartxerox`.
- One Maven build and one deployable application.
- One primary relational database. Existing service-specific database assumptions must be reviewed and consolidated deliberately; do not silently discard or merge data.
- Private document storage remains outside the public web root.
- ClamAV remains an external infrastructure dependency for malware scanning.
- Payment gateway integration remains behind the existing gateway abstraction.
- Module-to-module calls become in-process application-service calls through explicit interfaces. External HTTP clients are removed only after equivalent behavior and tests exist.

## Security integration

The existing services each define their own security filters and filter chains. These cannot simply be component-scanned together. Consolidation must produce one explicit security configuration with distinct authorization rules for customer, shop-admin, internal-module, payment-webhook, and print-agent routes. Preserve the existing API-key protections while replacing service-to-service secrets with internal calls where appropriate. Never make all routes public to resolve configuration conflicts.

## Migration sequence

1. Preserve the source repositories and record their current default-branch commits.
2. Inventory source, test, resource, documentation, and infrastructure files; identify collisions.
3. Migrate business code and tests into the destination package boundaries.
4. Create one root Maven build and one application entry point; remove duplicate service entry points from component scanning.
5. Consolidate properties, database configuration, security, exception handling, and health endpoints.
6. Replace inter-service HTTP clients with module interfaces and in-process calls, with tests for each changed boundary.
7. Integrate Docker Compose, MySQL, ClamAV, environment variables, and the web/gateway assets.
8. Run the complete test suite, fix failures, and rerun. Verify application startup and end-to-end flows.
9. Push the verified consolidated project and confirm GitHub Actions succeeds.
10. Only then, after confirming every source repository's content is represented and the destination is recoverable, delete the seven source repositories.

## Safety constraints

- Do not delete or archive source repositories before successful consolidation and verification.
- Do not overwrite conflicting files without comparing their contents and preserving required behavior.
- Do not claim a module is migrated merely because its directory exists.
- Keep a migration inventory mapping every source file to its destination or documenting why it is intentionally excluded.
- Record build/test evidence for each migration stage.


## Execution progress (2026-12-23)

- [x] Preserve all seven source repositories; no source repository has been deleted.
- [x] Create the `modular-monolith-migration` branch and draft PR #1.
- [x] Transfer Document, Pricing, Printer, Order, Payment and Print Queue source packages, tests and API documentation into the destination.
- [x] Consolidate the application entry point under `com.smartxerox` so all bounded contexts are component-scanned.
- [x] Consolidate module-specific API-key filters into one security filter chain and retain deny-by-default routing.
- [x] Namespace module health endpoints and scope exception advice to each bounded context.
- [x] Consolidate MySQL, ClamAV and private document storage into one Docker Compose deployment.
- [x] Replace the internal HTTP adapters with in-process calls for Shop, Document, Pricing, Order, Payment, Printer and Print Queue.
- [x] GitHub Actions Maven verification passed on the migration branch before the in-process refactor: 171 Java source files compiled; 98 tests passed with 0 failures and 0 errors.
- [x] Re-run and pass CI after the in-process refactor: 171 Java source files compiled; 98 tests passed with 0 failures and 0 errors.
- [x] Validate Docker Compose configuration and build the application container in CI.\n- [x] Start the full Docker Compose stack in CI and verify gateway/application health; the gateway returned `UP`. The CI cleanup step also completed successfully.\n- [x] Implement scheduled 24-hour document retention with retry-on-next-scan behavior and unit tests.\n- [ ] Run full platform end-to-end smoke tests against real module services.
- [ ] Review schema/table names, transaction boundaries, authorization and document-retention behavior.
- [ ] Merge the pull request only after all checks pass.
- [ ] Delete source repositories only after the merged destination is verified and recoverable.

The migration is not complete until every unchecked verification item above is closed. The source repositories remain the recovery copies.
