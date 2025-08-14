# Banking Fraud Detection — Starter Repo

A minimal, dockerized real-time fraud detection pipeline:
- **ingest-api** → publish transactions to Kafka
- **stream-gateway** → enrich (via feature-service) → `txn.enriched.v1`
- **model-scoring** (FastAPI) called by **scoring-worker** → `risk.scores.v1`
- **alert-orchestrator** → ALLOW/STEP_UP/BLOCK → `alerts.v1`
- **case-service** persists alerts to Postgres
- Observability: Prometheus + Grafana; metrics exposed via Spring Actuator and `/metrics` (model-scoring)

## Quickstart

```bash
docker compose build
docker compose up -d
# Smoke test:
curl -XPOST http://localhost:8080/v1/transactions -H 'Content-Type: application/json' -d '{
  "event_id":"e1","occurred_at":"2024-08-01T12:00:00Z","account_id":"A123","customer_id":"C9",
  "amount":2499.99,"currency":"INR","channel":"MOBILE","merchant_id":"M55","mcc":"4829",
  "device_id":"NEW-DEVICE-1","ip":"49.204.21.11","status":"AUTH_OK"
}'
```
Then watch topics and services logs:
- Redpanda Console (optional) or `docker logs -f` for each service
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000 (default admin/admin)

> Dev notes: Payloads use JSON serializers to reduce Avro complexity. Replace with Avro later if needed.