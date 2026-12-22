#!/usr/bin/env bash
set -Eeuo pipefail
BASE=http://localhost:8080
SHOP_KEY="$SHOP_ADMIN_API_KEY"
DOC_KEY="$DOCUMENT_SERVICE_KEY"
PAY_SECRET="$PAYMENT_WEBHOOK_SECRET"
PRINTER_KEY="$PRINTER_ADMIN_KEY"
AGENT_KEY="$PRINT_AGENT_KEY"

for i in $(seq 1 180); do curl -fsS "$BASE/health" >/dev/null && break || sleep 5; done
curl -fsS "$BASE/health" >/dev/null
scanner_ready=false
for i in $(seq 1 120); do
  if docker compose exec -T clamav clamdscan --ping=2 >/dev/null 2>&1; then scanner_ready=true; break; fi
  sleep 5
done
test "$scanner_ready" = true

python3 - <<'PY'
from pathlib import Path
nl=b"\n"
stream=b"BT /F1 12 Tf 72 720 Td (SmartXerox E2E) Tj ET"+nl
objs=[b"<< /Type /Catalog /Pages 2 0 R >>",b"<< /Type /Pages /Kids [3 0 R] /Count 1 >>",b"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Resources << /Font << /F1 5 0 R >> >> /Contents 4 0 R >>",b"<< /Length "+str(len(stream)).encode()+b" >>"+nl+b"stream"+nl+stream+b"endstream",b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"]
data=b"%PDF-1.4"+nl
offs=[0]
for i,obj in enumerate(objs,1):
 offs.append(len(data)); data+=f"{i} 0 obj".encode()+nl+obj+nl+b"endobj"+nl
xref=len(data); data+=b"xref"+nl+f"0 {len(objs)+1}".encode()+nl+b"0000000000 65535 f "+nl
for off in offs[1:]: data+=f"{off:010d} 00000 n ".encode()+nl
data+=b"trailer"+nl+f"<< /Size {len(objs)+1} /Root 1 0 R >>".encode()+nl+b"startxref"+nl+str(xref).encode()+nl+b"%%EOF"+nl
Path("/tmp/smartxerox-e2e.pdf").write_bytes(data)
PY

echo "[E2E] shop"
shop=$(curl -fsS -X POST "$BASE/api/v1/shops" -H "X-Shop-Admin-Key: $SHOP_KEY" -H "Content-Type: application/json" -d '{"name":"E2E Xerox Shop","ownerName":"CI Owner","phone":"+919876543210","address":"Hyderabad, Telangana, India"}')
shop_id=$(jq -r '.id' <<<"$shop")
curl -fsS -X PATCH "$BASE/api/v1/shops/$shop_id/status" -H "X-Shop-Admin-Key: $SHOP_KEY" -H "Content-Type: application/json" -d '{"status":"OPEN"}' >/dev/null
curl -fsS "$BASE/api/v1/shops/$shop_id/availability" | jq -e '.acceptingOrders == true' >/dev/null
curl -fsS "$BASE/api/v1/shops/$shop_id/qr" -o /tmp/smartxerox-qr.png
test -s /tmp/smartxerox-qr.png

echo "[E2E] document upload and scan"
upload=$(curl -sS -w '\n%{http_code}' -X POST "$BASE/api/v1/documents" -H "X-Document-Service-Key: $DOC_KEY" -F "file=@/tmp/smartxerox-e2e.pdf;type=application/pdf")
http_code=$(tail -n 1 <<<"$upload")
document=$(sed '$d' <<<"$upload")
if [[ "$http_code" != "201" ]]; then
 echo "Document upload returned HTTP $http_code: $document"
 docker compose logs --no-color --tail=120 smartxerox-app clamav || true
 exit 1
fi
document_id=$(jq -r '.id' <<<"$document")
pages=$(jq -r '.pageCount' <<<"$document")
jq -e '.scanStatus == "CLEAN" and .pageCount == 1' <<<"$document" >/dev/null

echo "[E2E] pricing"
curl -fsS -X POST "$BASE/api/v1/pricing/quote" -H "Content-Type: application/json" -d "{\"shopId\":\"$shop_id\",\"pageCount\":$pages,\"copies\":1,\"selectedPageCount\":1,\"paperSize\":\"A4\",\"sides\":\"SIMPLEX\",\"color\":false}" | jq -e '.total > 0' >/dev/null

echo "[E2E] order"
order=$(curl -fsS -X POST "$BASE/api/v1/orders" -H "Content-Type: application/json" -d "{\"shopId\":\"$shop_id\",\"documentId\":\"$document_id\",\"selectedPageCount\":1,\"copies\":1,\"paperSize\":\"A4\",\"sides\":\"SIMPLEX\",\"color\":false}")
order_id=$(jq -r '.order.orderId' <<<"$order")
order_token=$(jq -r '.accessToken' <<<"$order")

echo "[E2E] payment"
payment=$(curl -fsS -X POST "$BASE/api/v1/payments" -H "Content-Type: application/json" -d "{\"orderId\":\"$order_id\",\"orderAccessToken\":\"$order_token\",\"idempotencyKey\":\"e2e-payment-$order_id\"}")
payment_id=$(jq -r '.payment.paymentId' <<<"$payment")
gateway_payment_id=$(jq -r '.payment.gatewayPaymentId' <<<"$payment")
webhook="{\"eventId\":\"e2e-event-$order_id\",\"paymentId\":\"$gateway_payment_id\",\"eventType\":\"payment.succeeded\"}"
signature=$(python3 -c 'import hmac,hashlib,sys;print(hmac.new(sys.argv[1].encode(),sys.argv[2].encode(),hashlib.sha256).hexdigest())' "$PAY_SECRET" "$webhook")
curl -fsS -X POST "$BASE/api/v1/payments/webhooks/mock" -H "X-Gateway-Signature: $signature" -H "Content-Type: application/json" -d "$webhook" | jq -e '.processed == true' >/dev/null

echo "[E2E] printer and inventory"
printer=$(curl -fsS -X POST "$BASE/api/v1/printers" -H "X-Printer-Admin-Key: $PRINTER_KEY" -H "Content-Type: application/json" -d "{\"shopId\":\"$shop_id\",\"name\":\"E2E Printer\",\"model\":\"CI Model\",\"colorSupported\":false,\"duplexSupported\":true,\"supportedPaperSizes\":[\"A4\"]}")
printer_id=$(jq -r '.printerId' <<<"$printer")
curl -fsS -X PATCH "$BASE/api/v1/printers/$printer_id/status" -H "X-Printer-Admin-Key: $PRINTER_KEY" -H "Content-Type: application/json" -d '{"status":"ONLINE"}' >/dev/null
curl -fsS -X POST "$BASE/api/v1/printers/$printer_id/inventory/refill" -H "X-Printer-Admin-Key: $PRINTER_KEY" -H "Content-Type: application/json" -d '{"paperSize":"A4","sheets":100,"lowStockThreshold":10,"idempotencyKey":"e2e-refill-100","actor":"CI","reason":"E2E refill"}' >/dev/null

echo "[E2E] print queue and completion"
job=$(curl -fsS -X POST "$BASE/api/v1/print-jobs" -H "Content-Type: application/json" -d "{\"orderId\":\"$order_id\",\"orderAccessToken\":\"$order_token\",\"printerId\":\"$printer_id\",\"idempotencyKey\":\"e2e-job-$order_id\"}")
job_id=$(jq -r '.jobId' <<<"$job")
dispatch=$(curl -fsS "$BASE/api/v1/print-jobs/agent/next?printerId=$printer_id" -H "X-Print-Agent-Key: $AGENT_KEY")
jq -e ".jobId == \"$job_id\"" <<<"$dispatch" >/dev/null
curl -fsS "$BASE/api/v1/print-jobs/agent/$job_id/document" -H "X-Print-Agent-Key: $AGENT_KEY" -o /tmp/smartxerox-print.pdf
test -s /tmp/smartxerox-print.pdf
curl -fsS -X PATCH "$BASE/api/v1/print-jobs/agent/$job_id/status" -H "X-Print-Agent-Key: $AGENT_KEY" -H "Content-Type: application/json" -d '{"status":"PRINTING"}' | jq -e '.status == "PRINTING"' >/dev/null
curl -fsS -X PATCH "$BASE/api/v1/print-jobs/agent/$job_id/status" -H "X-Print-Agent-Key: $AGENT_KEY" -H "Content-Type: application/json" -d '{"status":"COMPLETED"}' | jq -e '.status == "COMPLETED"' >/dev/null
curl -fsS "$BASE/api/v1/orders/$order_id" -H "X-Order-Access-Token: $order_token" | jq -e '.status == "READY_FOR_PICKUP"' >/dev/null
curl -fsS "$BASE/api/v1/payments/$payment_id" -H "X-Order-Access-Token: $order_token" | jq -e '.status == "VERIFIED"' >/dev/null
echo "SmartXerox E2E smoke test PASSED."
