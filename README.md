# PayStream — Instant Payments Platform

## How to run

```bash
# Start infrastructure
docker compose up -d

# Create Kafka topics
docker exec -it paystream-kafka kafka-topics \
  --bootstrap-server localhost:9092 \
  --create --topic payments.submitted --partitions 6 --replication-factor 1

docker exec -it paystream-kafka kafka-topics \
  --bootstrap-server localhost:9092 \
  --create --topic payments.processed --partitions 6 --replication-factor 1

# Start payment-ingestor (port 8080) in IntelliJ
# Start payment-processor (port 8081) in IntelliJ
```

## Message flow

1. Client sends POST /api/payments to payment-ingestor on port 8080
2. Ingestor validates the request body using Bean Validation
3. Ingestor checks debit account exists and is ACTIVE in MySQL
4. Ingestor checks credit account exists and is ACTIVE in MySQL
5. Ingestor checks for duplicate paymentId — returns 409 if seen before
6. Ingestor publishes PaymentEvent to payments.submitted topic
7. Ingestor returns 202 Accepted to the client immediately
8. payment-processor consumes the event from payments.submitted
9. Processor applies business rules — amount > £250,000 = HELD
10. Processor saves PaymentOutcome row to MySQL
11. Processor commits Kafka offset only after DB write succeeds
12. Live counters updated — visible at GET /api/metrics/summary

## Kafka config choices

### Producer (payment-ingestor)
- acks=all — maximum durability, all replicas confirm before ack
- enable.idempotence=true — prevents duplicates on producer retry
- linger.ms=5 — small batch wait improves throughput at high volume
- compression.type=snappy — 60% payload reduction, low CPU cost

### Consumer (payment-processor)
- auto.offset.reset=earliest — resume from last offset on restart
- max.poll.records=10 — safe for DB writes, avoids session timeout
- ack-mode=MANUAL_IMMEDIATE — commit only after DB write succeeds
- concurrency=6 — matches 6 partitions for maximum parallelism

## Endpoints

### payment-ingestor (port 8080)
- POST /api/payments — submit a payment
- GET /api/accounts/search?accountId= — get account details
- GET /actuator/health — health check

### payment-processor (port 8081)
- GET /api/metrics/summary — live in-memory counters
- GET /api/reports/summary — aggregate counts from DB
- GET /api/reports/activity — paginated payment outcomes
- GET /api/accounts/history?accountId= — payment history
- GET /actuator/health — health check

## Resilience

- Circuit breaker pattern on DB calls via Resilience4j
- Kafka producer retries with exponential backoff
- Manual offset commit — no message lost if DB fails
- Docker restart:always — processor auto-restarts on crash
- In-memory idempotency store prevents duplicate payments