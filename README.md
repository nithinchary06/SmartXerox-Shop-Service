# SmartXerox

SmartXerox is a Java 17 / Spring Boot modular monolith for QR-based Xerox ordering and shop operations.

## Architecture
One Spring Boot application, one Maven build, one primary MySQL database, and independently bounded Java packages:
- `shop` — shop registration, lookup, availability and QR generation
- `document` — private PDF upload/storage, validation and ClamAV scanning
- `pricing` — shop pricing profiles and server-side quote calculation
- `order` — order lifecycle and pricing snapshots
- `payment` — payment orchestration, mock gateway, webhook verification and refunds
- `printer` — printer readiness and paper inventory
- `queue` — print-job queue and print-agent coordination

Modules run in one JVM. Internal calls now use in-process module adapters between Shop, Document, Pricing, Order, Payment, Printer and Print Queue. The original public REST controllers remain the external API boundary.

## Run with Docker Compose
1. Copy `.env.example` to `.env`.
2. Replace every placeholder secret with a unique, strong value.
3. Run `docker compose up --build -d`.
4. Check http://localhost:8080/health.
5. Shop QR pages are served under http://localhost:8080/shop/{shopCode}.

MySQL and ClamAV are infrastructure dependencies. Uploaded documents are stored in a private persistent volume and automatically deleted with their metadata after 24 hours by the scheduled retention worker (configurable through `DOCUMENT_RETENTION_HOURS`).

## Run locally
Create a MySQL database named `smartxerox`, start ClamAV, export variables from `.env.example`, then run `mvn clean verify` and `mvn spring-boot:run`.

## Important limitations
- Payment gateway remains MOCK only.
- Production print-agent deployment and physical printer integration are not included.
- The 24-hour document-retention policy needs end-to-end verification.
- Full customer-to-print workflow, including real payment and physical printer integration, still requires end-to-end validation.
- Review secrets, authorization, TLS, rate limiting, retention and monitoring before public deployment.

## API documentation
- [Shop API](docs/API.md)
- [Document API](docs/document/API.md)
- [Pricing API](docs/pricing/API.md)
- [Order API](docs/order/API.md)
- [Payment API](docs/payment/API.md)
- [Printer API](docs/printer/API.md)
- [Print Queue API](docs/print-queue/API.md)

See [migration plan](docs/MODULAR_MONOLITH_MIGRATION.md).
