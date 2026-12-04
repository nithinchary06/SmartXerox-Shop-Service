# Document Management & Security Service

## Purpose

The Document Service owns customer-uploaded print files. It validates uploads, stores files privately, records metadata, and controls whether a document may proceed to pricing and order creation. It does not create orders, calculate prices, collect payments, or communicate with printers.

## MVP scope

- Accept PDF uploads only in the first release.
- Enforce a configurable maximum upload size (default: 20 MiB).
- Verify the file signature and parse the PDF; do not trust the filename or browser MIME type.
- Reject encrypted/password-protected, malformed, empty, or zero-page PDFs.
- Calculate and persist page count, byte size, SHA-256 checksum, detected media type, upload timestamp, and scan status.
- Store files outside the web root in a private storage directory using server-generated opaque identifiers.
- Never expose filesystem paths or public static file URLs.
- Provide metadata/status retrieval and controlled download for authorized internal services.
- Integrate malware scanning through an interface. Uploads must remain unavailable for printing until a scanner returns CLEAN. Scanner unavailable/errors fail closed.

## Explicit non-goals

- DOC/DOCX/PPT/XLS conversion (later phase).
- Pricing, print settings, order creation, payment, printer queue, or customer-facing UI.
- Public anonymous document download.
- Malware scanner implementation tied to a specific host in the first commit; the scanner adapter will be configured separately.

## Document lifecycle

`UPLOADED -> VALIDATING -> SCANNING -> CLEAN`

Terminal or blocking outcomes: `REJECTED`, `MALICIOUS`, `SCAN_FAILED`, `QUARANTINED`.

Only `CLEAN` documents may be referenced by downstream order/pricing services. No status may be set to CLEAN by a client request.

## Initial API contract

Base path: `/api/v1/documents`

- `POST /` — multipart upload; returns 202 with document ID and current processing status.
- `GET /{documentId}` — metadata and lifecycle status; no file bytes.
- `GET /{documentId}/content` — internal authenticated download, only when status is CLEAN.
- `DELETE /{documentId}` — request deletion; idempotent and restricted to the owning customer/order context.

Upload fields:
- `file`: PDF binary.
- `shopCode`: shop identifier from the QR flow (validated against Shop Service before accepting upload).
- `customerSessionId`: opaque session identifier; must not be treated as authentication by itself.

The upload endpoint must enforce request size limits at both proxy/container and application layers.

## Security requirements

- Validate extension, declared MIME type, PDF magic bytes, and actual parser result; the parser result is authoritative.
- Generate storage names server-side; normalize/reject suspicious filenames and never use a client filename as a path.
- Use private storage with least-privilege filesystem permissions.
- Compute SHA-256 while streaming; avoid loading unbounded uploads fully into memory.
- Apply upload rate limits and per-session quotas before public launch.
- Keep malware scanning fail-closed. Scanner timeouts, socket errors, and unavailable scanner states cannot result in CLEAN.
- Do not log document contents, raw customer filenames, or secrets.
- Enforce ownership/authorization for metadata, deletion, and content access.
- Configure retention and deletion through a later lifecycle/cleanup feature; do not silently retain files indefinitely.

## Persistence model

Initial `Document` record:
- `id` (UUID)
- `shopCode`
- `customerSessionId` (opaque reference; later replace/associate with authenticated customer identity)
- `originalFilename` (sanitized display-only value)
- `storageKey` (opaque server-generated key)
- `mediaType`
- `sizeBytes`
- `pageCount`
- `sha256`
- `status`
- `failureCode` (non-sensitive machine-readable reason)
- `createdAt`, `updatedAt`

## Integration contract

- Shop Service remains the source of truth for shop identity and availability.
- Document Service calls the Shop Service availability endpoint before accepting an upload. A shop that is not OPEN cannot accept a new document upload.
- Pricing and Order services may consume only documents with status CLEAN.
- Cross-service calls use configured service URLs and timeouts; no shared database.
- Downstream services receive document IDs and metadata, never storage paths.

## Test plan / acceptance criteria

1. Valid PDF upload is persisted privately and metadata is returned.
2. Non-PDF bytes renamed to .pdf are rejected.
3. Empty, malformed, encrypted, and zero-page PDFs are rejected.
4. Oversized upload is rejected without unbounded memory use.
5. Stored checksum matches the original upload bytes.
6. Scanner CLEAN permits controlled retrieval; MALICIOUS blocks retrieval.
7. Scanner timeout/unavailable/error results in SCAN_FAILED and blocks retrieval.
8. A caller cannot read/delete another session's document.
9. A non-OPEN or unknown shop cannot accept an upload.
10. Storage failures do not leave a database record falsely marked CLEAN.
