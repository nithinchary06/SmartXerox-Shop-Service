# API Reference
Base: `http://localhost:8081/api/v1/shops`

## Authentication
Shop management mutations require the configured admin key in the `X-Shop-Admin-Key` header. Configure it using `ADMIN_API_KEY`. If the key is not configured, mutation endpoints fail closed with HTTP 503. A missing or incorrect key returns HTTP 401.

This service-level key is intended for development/early integration only. Use HTTPS and replace it with proper user/owner authentication before production.

## Register
POST `/` — requires admin key.
```json
{"name":"Sri Sai Xerox","ownerName":"Shop Owner","phone":"+919876543210","address":"Shop 12, Hyderabad, Telangana"}
```
Returns 201. New shops default to CLOSED.

Example:
```bash
curl -X POST http://localhost:8081/api/v1/shops \
  -H "Content-Type: application/json" \
  -H "X-Shop-Admin-Key: $ADMIN_API_KEY" \
  -d '{"name":"Sri Sai Xerox","ownerName":"Shop Owner","phone":"+919876543210","address":"Shop 12, Hyderabad, Telangana"}'
```

## Get shop
- GET `/{uuid}` — public
- GET `/code/{shopCode}` — public

## Availability
GET `/{uuid}/availability` — public.
Returns status and `acceptingOrders` (true only for OPEN).

## Update status
PATCH `/{uuid}/status` — requires admin key.
```json
{"status":"OPEN"}
```
Statuses: OPEN, CLOSED, TEMPORARILY_UNAVAILABLE.

## QR PNG
GET `/{uuid}/qr` — public.
Returns PNG whose payload is the configured public URL plus shop code.
