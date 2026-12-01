# API Reference
Base: `http://localhost:8081/api/v1/shops`

## Register
POST `/`
```json
{"name":"Sri Sai Xerox","ownerName":"Shop Owner","phone":"+919876543210","address":"Shop 12, Hyderabad, Telangana"}
```
Returns 201. New shops default to CLOSED.

## Get shop
GET `/{uuid}`
GET `/code/{shopCode}`

## Availability
GET `/{uuid}/availability`
Returns status and acceptingOrders (true only for OPEN).

## Update status
PATCH `/{uuid}/status`
```json
{"status":"OPEN"}
```
Statuses: OPEN, CLOSED, TEMPORARILY_UNAVAILABLE.

## QR PNG
GET `/{uuid}/qr`
Returns PNG whose payload is the configured public URL plus shop code.

**Security warning:** status-changing endpoint is not authenticated in this initial version. Keep service local until authorization is implemented.
