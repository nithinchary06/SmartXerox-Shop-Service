# SmartXerox-Shop-Service

Independent Spring Boot service for SmartXerox shop registration, shop information management, availability control, and QR-based shop identification.

## Stack
- Java 17, Spring Boot 3.4.5, Maven
- Spring Data JPA / Hibernate
- MySQL (runtime) and H2 (tests)
- ZXing QR generation
- Spring Security with a configurable admin API key

## Run locally
1. Create the MySQL database `smartxerox_shop_db`.
2. Set the environment variables listed in `.env.example`, including a strong `ADMIN_API_KEY`.
3. Run `mvn spring-boot:run`.

## API
See [API documentation](docs/API.md).

Management endpoints (shop registration and status changes) require `X-Shop-Admin-Key`. Read-only shop lookup, availability, and QR endpoints are public.

## Tests
Run `mvn clean verify`. Tests use an isolated H2 database.

## Security
Do not expose this service publicly without HTTPS, a strong secret key, and a production-grade authentication/authorization plan. The API key is a temporary service-level admin control, not per-shop identity.
